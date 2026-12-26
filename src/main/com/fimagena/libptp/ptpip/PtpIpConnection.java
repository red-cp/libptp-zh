/*  Copyright (C) 2017 Fimagena (fimagena at gmail dot com)

    This file is part of libptp.

    This library is free software; you can redistribute it and/or
    modify it under the terms of the GNU Lesser General Public
    License as published by the Free Software Foundation; either
    version 2.1 of the License, or (at your option) any later version.

    This library is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
    Lesser General Public License for more details.

    You should have received a copy of the GNU Lesser General Public
    License along with this library; see the file COPYING.  If not, 
    see <http://www.gnu.org/licenses/>.
*/

package com.fimagena.libptp.ptpip;

import com.fimagena.libptp.PtpDataType;
import com.fimagena.libptp.PtpExceptions;
import com.fimagena.libptp.PtpOperation;
import com.fimagena.libptp.PtpEvent;
import com.fimagena.libptp.PtpTransport;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * PTP/IP 传输层实现。
 * 负责与相机建立 TCP 连接（命令通道和事件通道），
 * 收发 PTP/IP 协议包，并向上层提供统一的传输接口。
 */
public class PtpIpConnection extends PtpTransport {
    public final static int MAX_QUEUE_SIZE = 500;

    private final static int PTP_VERSION_MAJOR = 1;
    private final static int PTP_VERSION_MINOR = 0;
    private final static int PTP_PORT = 15740;// PTP/IP 标准端口

    private final static int SESSION_ID = 1; // only one session per connection for PtpIp - use this id ，PTP/IP 每个连接只支持一个会话

    private final static long PING_TIMEGAP = 20000; // ping after 20 seconds of inactivity 20秒无活动则发送探活包

    private final static Logger LOG = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    static {
        LOG.setLevel(Level.SEVERE);
    }

    // ----- 内部地址与主机标识类 ------------------------------------------------
    public static class PtpIpAddress extends PtpTransport.ResponderAddress {
        protected InetSocketAddress mTcpAddress;

        public PtpIpAddress(InetAddress address) {
            this(address, PTP_PORT);
        }

        public PtpIpAddress(InetAddress address, int port) {
            mTcpAddress = new InetSocketAddress(address, port);
        }

        public String toString() {
            return mTcpAddress.toString();
        }
    }


    public static class PtpIpHostId extends PtpTransport.HostId {
        protected short[] mGuid;
        protected String mFriendlyName;
        protected int mVersionMajor, mVersionMinor;

        public PtpIpHostId(short[] guid, String friendlyName) {
            this(guid, friendlyName, PTP_VERSION_MAJOR, PTP_VERSION_MINOR);
        }

        public PtpIpHostId(short[] guid, String friendlyName, int versionMajor, int versionMinor) {
            mGuid = guid;
            mFriendlyName = friendlyName;
            mVersionMajor = versionMajor;
            mVersionMinor = versionMinor;
        }
    }

    // ----- 成员变量 ------------------------------------------------------------
    private PtpIpAddress mAddress;
    private PtpIpHostId mHostId;

    // 两条 TCP 连接：命令通道（请求/响应/数据）和事件通道（仅接收事件）
    private TcpConnection mCommandConnection;
    private TcpConnection mEventConnection;

    // TcpConnections send us PtpPackets in our incoming queue... 所有从 TCP 连接收到的原始包都会先放入此队列，由监听线程分发
    private BlockingDeque<PtpIpPacket> mPacketInQueue = new LinkedBlockingDeque<>(MAX_QUEUE_SIZE);
    // ...which we then distribute into various outgoing queues 初始化阶段的包（用于连接握手），由 connect() 方法消费
    private BlockingQueue<PtpIpPacket> mInitPacketOutQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);
    // 事务相关的包（请求、响应、数据、取消事件等），由 PtpIpSession 消费
    private BlockingDeque<PtpIpPacket> mTransactionPacketOutQueue = new LinkedBlockingDeque<>(MAX_QUEUE_SIZE);
    // 向上层（PtpConnection）转发的 PTP 事件队列
    private BlockingQueue<PtpEvent> mEventOutQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);

    @Override
    public BlockingQueue<PtpEvent> getEventQueue() {
        return mEventOutQueue;
    }

    private enum ConnectionStatus {INITIALIZED, CONNECTED, CLOSED}

    private ConnectionStatus mStatus;

    // 当前连接上唯一的会话（PTP/IP 每个连接只允许一个会话）
    private PtpIpSession mSingleSession;

    // 后台包监听线程
    private PtpIpPacketListener mPtpIpPacketListener;

    // ----- 内部监听线程：核心包分发器 --------------------------------------------
    private class PtpIpPacketListener extends Thread {

        // 辅助方法：向队列放入包，忽略中断
        private void putBlocking(BlockingQueue<PtpIpPacket> queue, PtpIpPacket packet) {
            while (true) {
                try {
                    queue.put(packet);
                    return;
                } catch (InterruptedException e) {
                }
            }
        }

        private void putFirstBlocking(BlockingDeque<PtpIpPacket> queue, PtpIpPacket packet) {
            while (true) {
                try {
                    queue.putFirst(packet);
                    return;
                } catch (InterruptedException e) {
                }
            }
        }

        private void putEvent(PtpEvent event) {
            if (mEventOutQueue == null) return;
            while (true) {
                try {
                    mEventOutQueue.put(event);
                    return;
                } catch (InterruptedException e) {
                }
            }
        }

        public void run() {
            PtpIpPacket packet = null;
            while (mStatus != ConnectionStatus.CLOSED) {

                // ---- 心跳探测：如果长时间无活动，发送 ProbeRequest ----
                // Check time since last traffic and send ping if over timeout value

                long remaining = PING_TIMEGAP - (System.currentTimeMillis() - Math.max(mCommandConnection.getLastActivityTimestamp(), mEventConnection.getLastActivityTimestamp()));
                if (remaining <= 0) {
                    // Sending ping when timing out; however, we're ignoring the pongs
                    try {
                        mEventConnection.sendPacket(new PtpIpPacket.ProbeRequest());
                    } catch (IOException e) {
                    }
                    remaining = PING_TIMEGAP;
                }
                try {
                    packet = mPacketInQueue.poll(remaining, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    continue;
                }
                if (packet == null) continue;

                // ---------------------------------------------------------------------------------
                // Process packets according to type
                // ---- 根据包类型进行分发 ----

                // ---------------------------------------------------------------------------------
                // Internal packets


                // if LoadStatus for a transaction --> send onwards
                // 1. 内部进度包（LoadStatus）：转发给事务队列
                if (packet instanceof PtpIpPacket.LoadStatus) {
                    if (((PtpIpPacket.LoadStatus) packet).mLoadedPacket instanceof PtpIpPacket.TransactionPacket)
                        putBlocking(mTransactionPacketOutQueue, packet);
                }

                // if Error --> something happened, let's close down and tell everybody
                // 2. 错误包：关闭连接，通知各队列和事件监听器
                else if (packet instanceof PtpIpPacket.Error) {
                    // close downward stack
                    close();

                    mSingleSession.setOpened(false);

                    // tell upward stack
                    putBlocking(mInitPacketOutQueue, packet);
                    putBlocking(mTransactionPacketOutQueue, packet);
                    putEvent(new PtpEvent.Error(((PtpIpPacket.Error) packet).mException));
                }

                // ---------------------------------------------------------------------------------
                // Probing packets

                // if Ping --> send Pong
                // 3. ProbeRequest：回应 ProbeResponse
                else if (packet instanceof PtpIpPacket.ProbeRequest) {
                    try {
                        packet.getSourceConnection().sendPacket(new PtpIpPacket.ProbeResponse());
                    } catch (IOException e) {
                    }
                }

                // if Pong --> ignore
                // ProbeResponse：忽略
                else if (packet instanceof PtpIpPacket.ProbeResponse) {
                }

                // ---------------------------------------------------------------------------------
                // Init packets

                // if InitPacket --> check for correct state and send onwards
                // 4. 初始化包（仅在 INITIALIZED 状态有效）
                else if (packet instanceof PtpIpPacket.InitPacket) {
                    if (mStatus == ConnectionStatus.INITIALIZED) putBlocking(mInitPacketOutQueue, packet);
                    else {
                        LOG.severe("PTPIP: Protocol violation (received InitPacket but not in Init state) - closing connection! " +
                                "PTPIP：协议违规（收到InitPacket但未处于Init状态）- 关闭连接！");
                        putFirstBlocking(mPacketInQueue, new PtpIpPacket.Error(new PtpIpExceptions.ProtocolViolation("Wrong PacketType: Received InitPacket but not in Init state!" +
                                "错误的PacketType：收到了InitPacket，但并未处于Init状态！")));
                    }
                }

                // ---------------------------------------------------------------------------------
                // Transaction packets

                // if Event --> send a layer upwards (and cancel also onwards to be sure)
                // 5. 事件包：转换为 PtpEvent，同时放入事务队列（处理取消事务）
                else if (packet instanceof PtpIpPacket.Event) {
                    PtpIpPacket.Event eventPacket = (PtpIpPacket.Event) packet;
                    putEvent(new PtpEvent(new PtpDataType.EventCode(eventPacket.mEventCode), new PtpDataType.UInt32(eventPacket.mTransactionId), eventPacket.mParameters));
                    if (eventPacket.mEventCode == PtpEvent.EVENTCODE_CancelTransaction)
                        putBlocking(mTransactionPacketOutQueue, packet);
                }

                // if TransactionPacket --> check for correct state and send onwards
                // 6. 事务包（请求/响应/数据）：仅在 CONNECTED 状态有效
                else if (packet instanceof PtpIpPacket.TransactionPacket) {
                    if (mStatus == ConnectionStatus.CONNECTED) putBlocking(mTransactionPacketOutQueue, packet);
                    else {
                        LOG.severe("PTPIP: Protocol violation (received TransactionPacket but not in Connected state) - closing connection!" +
                                "PTPIP：协议违规（收到 TransactionPacket，但未处于已连接状态） - 关闭连接！");
                        putFirstBlocking(mPacketInQueue, new PtpIpPacket.Error(new PtpIpExceptions.ProtocolViolation("Wrong PacketType: Received TransactionPacket but not in Connected state!" +
                                "错误的PacketType：收到了TransactionPacket，但未处于Connected状态！")));
                    }
                }

                // ---------------------------------------------------------------------------------
                // if Other --> can't happen, there is nothing else --> Error
                else {
                    LOG.severe("PTPIP: Encountered unknown internal packet type!" +
                            "PTPIP：遇到未知的内部数据包类型！");
                    putFirstBlocking(mPacketInQueue, new PtpIpPacket.Error(new PtpIpExceptions.MalformedPacket("Unknown internal packet type!" +
                            "未知的内部数据包类型！")));
                }
            }

            // We're done listening, remove reference - not strictly necessary but the Thread is toast - might as well clean up resources
            mPtpIpPacketListener = null;
        }
    }

    // ----- 构造函数 ------------------------------------------------------------
    public PtpIpConnection() {
        this(null);
    }

    public PtpIpConnection(BlockingQueue<PtpEvent> eventOutQueue) {
        // we use only one packet-queue for both TCP-channels
        // 两个 TCP 连接共享同一个输入队列
        mCommandConnection = new TcpConnection(mPacketInQueue);
        mEventConnection = new TcpConnection(mPacketInQueue);

        // ability to set EventOutQueue only used for add'l session based on add'l connection with same EventQueue
        if (eventOutQueue != null) mEventOutQueue = eventOutQueue;

        mSingleSession = new PtpIpSession(this, mTransactionPacketOutQueue);

        mStatus = ConnectionStatus.INITIALIZED;
    }
    // ----- 传输层接口实现 -------------------------------------------------------

    /**
     * 获取设备信息（通过执行 GetDeviceInfo 事务）。
     * GetDeviceInfo 允许在打开会话之前调用；按 PTP 规范，会话外调用时
     * SessionID 和 TransactionID 都必须为 0，因此这里使用空事务。
     */
    @Override
    public PtpDataType.DeviceInfoDataSet getDeviceInfo() throws TransportDataError, TransportIOError, TransportOperationFailed, PtpExceptions.PtpProtocolViolation {
        // 会话外调用 GetDeviceInfo，TransactionID 固定为 0
        PtpOperation.Response response = mSingleSession.executeNullTransaction(PtpOperation.createRequest(PtpOperation.OPSCODE_GetDeviceInfo));
        response.validate();
        if (!response.isSuccess())
            throw new PtpIpExceptions.OperationFailed("GetDeviceInfo", response.getResponseCode());
        return (PtpDataType.DeviceInfoDataSet) response.getData();
    }

    /**
     * 打开会话（PTP/IP 每个连接只能有一个会话，若已打开则创建新连接）
     */
    @Override
    public PtpTransport.Session openSession() throws TransportDataError, TransportIOError, TransportOperationFailed, PtpExceptions.PtpProtocolViolation {
        if (mSingleSession.isOpened()) {
            // 若当前会话已打开，则新建立一个连接（但上层没有引用，会导致泄漏，这里仅作为示例）
            PtpIpConnection connection = new PtpIpConnection(mEventOutQueue);
            connection.connect(mAddress, mHostId);
            return connection.openSession();
            //FIXME: add'l connection is never properly closed - no reference is being held
        }

        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_OpenSession);
        request.setParameters(new long[]{SESSION_ID});
        // 按规范，OpenSession 的 SessionID 和 TransactionID 都为 0
        PtpOperation.Response response = mSingleSession.executeNullTransaction(request);
        response.validate();
        if (!response.isSuccess()) throw new PtpIpExceptions.OperationFailed("OpenSession", response.getResponseCode());
        mSingleSession.setOpened(true);

        return mSingleSession;
    }

    // 供 PtpIpSession 调用的发送方法
    protected void sendCommandChannelPacket(PtpIpPacket packet) throws IOException {
        mCommandConnection.sendPacket(packet);
    }

    protected void sendEventChannelPacket(PtpIpPacket.Event packet) throws IOException {
        mEventConnection.sendPacket(packet);
    }

    /**
     * 辅助方法：连接一个通道（命令或事件），发送初始化包，等待预期的应答
     */
    private PtpIpPacket.InitPacket connectChannel(TcpConnection tcpConnection, InetSocketAddress address, PtpIpPacket.InitPacket initPacket, Class expectedAnswer)
            throws PtpIpExceptions.IOError, PtpIpExceptions.MalformedPacket, PtpIpExceptions.ProtocolViolation, PtpIpExceptions.OperationFailed {
        try {
            tcpConnection.connect(address);
            tcpConnection.sendPacket(initPacket);
        } catch (IOException e) {
            close();
            throw new PtpIpExceptions.IOError("Could not connect channel!无法连接通道！", e);
        }

        // takeBlocking
        PtpIpPacket packet = null;
        while (packet == null) {
            try {
                packet = mInitPacketOutQueue.take();
            } catch (InterruptedException e) {
            }
        }

        if (packet instanceof PtpIpPacket.InitFail)
            throw new PtpIpExceptions.OperationFailed("InitRequest", ((PtpIpPacket.InitFail) packet).mReason);
        PtpIpExceptions.testError(packet);
        PtpIpExceptions.testType(packet, expectedAnswer);

        return (PtpIpPacket.InitPacket) packet;
    }

    @Override
    public boolean isConnected() {
        return mStatus == ConnectionStatus.CONNECTED;
    }

    /**
     * 建立连接：先进行命令通道握手，再进行事件通道握手。
     */
    @Override
    public void connect(PtpTransport.ResponderAddress address, PtpTransport.HostId hostId)
            throws PtpIpExceptions.IOError, PtpIpExceptions.MalformedPacket, PtpIpExceptions.ProtocolViolation, PtpIpExceptions.OperationFailed {
        mHostId = (PtpIpHostId) hostId;
        mAddress = (PtpIpAddress) address;

        mPtpIpPacketListener = new PtpIpPacketListener();
        mPtpIpPacketListener.start();

        // -----------------------------------------------------------------------------------------
        // Open command and event channel
        //打开命令和事件通道

        try {
            // 命令通道握手
            PtpIpPacket.InitPacket initAck = connectChannel(mCommandConnection, mAddress.mTcpAddress, new PtpIpPacket.InitCommandRequest(mHostId), PtpIpPacket.InitCommandAck.class);
            long mConnectionNumber = ((PtpIpPacket.InitCommandAck) initAck).mConnectionNumber;
            // 事件通道握手
            connectChannel(mEventConnection, mAddress.mTcpAddress, new PtpIpPacket.InitEventRequest(mConnectionNumber), PtpIpPacket.InitEventAck.class);
        } catch (PtpIpExceptions.IOError | PtpIpExceptions.MalformedPacket | PtpIpExceptions.ProtocolViolation e) {
            close();
            throw e;
        }
        mStatus = ConnectionStatus.CONNECTED;
    }


    @Override
    public boolean isClosed() {
        return mStatus == ConnectionStatus.CLOSED;
    }

    /**
     * 关闭连接：停止监听线程，关闭两个 TCP 通道。
     */
    public void close() {
        // stop listening
        mStatus = ConnectionStatus.CLOSED;
        if (mPtpIpPacketListener != null) mPtpIpPacketListener.interrupt();

        mSingleSession.setOpened(false);

        // shutdown TCP connections without further noise
        // 关闭TCP连接，不再产生干扰
        mEventConnection.close();
        mCommandConnection.close();
    }
}
