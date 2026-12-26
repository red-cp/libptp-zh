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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.logging.Logger;

/**
 * 底层TCP Socket封装，负责收发PTP/IP包并放入队列
 */
public class TcpConnection {
    private Socket mSocket;
    private OutputStream mOut;
    private InputStream mIn;
    private long mLastActivityTimestamp;
    private boolean mIsClosed = false;

    private final static Logger LOG = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    private BlockingQueue<PtpIpPacket> mPacketOutQueue;

    private void putBlocking(PtpIpPacket packet) {
        while (true) {
            try {
                mPacketOutQueue.put(packet);
                return;
            } catch (InterruptedException e) {
            }
        }
    }


    private class TcpListener extends Thread {

        private PtpIpPacket.ReadingListener mReadingListener = new PtpIpPacket.ReadingListener() {
            @Override
            public void onLoaded(PtpIpPacket packet, int loadedBytes) {
                putBlocking(new PtpIpPacket.LoadStatus(packet, loadedBytes));
            }
        };

        public void run() {
            PtpIpPacket packet;
            while (true) {
                try {
                    packet = PtpIpPacket.readPacket(mIn, mReadingListener);
                    packet.setSourceConnection(TcpConnection.this);
                    mLastActivityTimestamp = System.currentTimeMillis();
                    LOG.info("PTPIP: Packet in  <== " + packet.toString());
                    putBlocking(packet);
                } catch (IOException | PtpIpExceptions.MalformedPacket e) {
                    // did we trigger this ourselves? --> shutdown listener and don't notify
                    if ((e instanceof IOException) && mIsClosed) return;

                    // something happened --> shutdown send error-packet upwards
                    LOG.severe("PTPIP: Error when receiving packet - closing connection! (" + e.getMessage() + ")");
                    try {
                        mIn.close();
                    } catch (Exception ex) {
                    }
                    try {
                        mOut.close();
                    } catch (Exception ex) {
                    }

                    packet = new PtpIpPacket.Error(e);
                    packet.setSourceConnection(TcpConnection.this);
                    putBlocking(packet);
                    return;
                }
            }
        }
    }


    public TcpConnection(BlockingQueue<PtpIpPacket> receivedPacketQueue) {
        mPacketOutQueue = receivedPacketQueue;
    }

    /**
     * 建立到相机的 TCP 连接，用于 PTP/IP 的命令通道或事件通道。
     * 连接成功后启动后台读线程，持续接收并解析相机发来的 PTP/IP 数据包。
     *
     * @param server 相机地址（IP 和端口，PTP/IP 默认端口 15740）
     * @throws IOException 建立连接失败时抛出，并会关闭已创建的 Socket
     */
    public void connect(InetSocketAddress server) throws IOException {
        try {
            mSocket = new Socket(); // 创建客户端 Socket，此时尚未连接
            mSocket.setSoTimeout(0); // 读取数据永不超时，没有数据时阻塞等待
            mSocket.setKeepAlive(true); // 开启 TCP 保活探测，及时发现对端掉线
            mSocket.setTcpNoDelay(true); // 关闭 Nagle 算法，小数据包立即发送，降低交互延迟
            mSocket.connect(server); // 阻塞式连接相机，建立 TCP 连接
            mOut = mSocket.getOutputStream();//向相机发送数据
            mIn = mSocket.getInputStream();//读取相机返回的数据
            mLastActivityTimestamp = System.currentTimeMillis(); // 记录最近通信时间，用于心跳判断
        } catch (IOException e) {
            LOG.severe("Error on establishing TCP connection - closing! (" + e.getMessage() + ")");
            close(); // 连接失败时关闭已创建的 Socket，释放资源
            throw e; // 继续向上层抛出连接异常
        }
        // 启动后台读线程，循环读取相机发送的 PTP/IP 数据包
        new TcpListener().start();
    }

    public void sendPacket(PtpIpPacket packet) throws IOException {
        LOG.info("PTPIP: Packet out ==> " + packet.toString());
        if ((mSocket == null) || (mSocket.isClosed()) || (!mSocket.isConnected())) throw new IOException();
        mOut.write(packet.serializePacket());
        mOut.flush();
        mLastActivityTimestamp = System.currentTimeMillis();
    }

    public void close() {
        LOG.info("PTPIP: Closing TCP connection");
        mIsClosed = true;
        try {
            mIn.close();
        } catch (Exception e) {
        }
        try {
            mOut.close();
        } catch (Exception e) {
        }
    }

    public long getLastActivityTimestamp() {
        return mLastActivityTimestamp;
    }
}