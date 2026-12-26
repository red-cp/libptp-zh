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

package com.fimagena.libptp;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * 管理一个物理连接（可能包含多个会话），维护设备信息、事件监听、会话集合
 */
public class PtpConnection {

    public interface EventCallbacks { // FIXME: these should be connection-specific, i.e., add connection-parameter
        void onError(Exception e);

        void onEvent(PtpEvent event);
    }

    private class EventListener extends Thread {
        public void run() {
            PtpEvent event;
            while (isConnected() && !mIsClosed) {
                // we stop listening when (a) we have closed the connection, or
                // (b) we get an error-packet up, or (c) transport is closed (to be sure - shouldn't happen)

                try {
                    event = mEventInQueue.take();
                } catch (InterruptedException e) {
                    continue;
                }

                if (event instanceof PtpEvent.Error) {
                    // connection's already gone, let's clean up session and tell everyone

                    mPtpSessions.clear();
                    //TODO: programmes might still hold references to sessions. They are invalidated now, so does it matter?

                    if (mListener != null) mListener.onError(((PtpEvent.Error) event).mException);
                } else if (mListener != null) mListener.onEvent(event);
            }
            mEventListener = null;
        }
    }

    private boolean mIsClosed = false;
    private EventListener mEventListener;

    private EventCallbacks mListener;

    private PtpTransport mTransport;
    private PtpTransport.ResponderAddress mAddress;
    private PtpDataType.DeviceInfoDataSet mDeviceInfo;
    private BlockingQueue<PtpEvent> mEventInQueue;

    private HashSet<PtpSession> mPtpSessions = new HashSet<>();

    public PtpConnection(PtpTransport transport) {
        mTransport = transport;
        mEventInQueue = mTransport.getEventQueue();
    }

    public PtpTransport.ResponderAddress getAddress() {
        return mAddress;
    }

    /**
     * 返回建连阶段获取并缓存的设备信息（GetDeviceInfo），不会重新发送网络请求。
     * 设备信息属于连接级数据，在一次连接内基本不变。
     */
    public PtpDataType.DeviceInfoDataSet getDeviceInfo() {
        return mDeviceInfo;
    }

    public List<PtpSession> getSessions() {
        return new ArrayList<>(mPtpSessions);
    }

    public void registerListener(EventCallbacks listener) {
        mListener = listener;
    }

    /**
     * 建立物理连接：完成传输层握手后，通过 TransactionID 为 0 的 GetDeviceInfo
     * 获取并缓存设备信息。此时尚未打开 PTP 会话。
     */
    public void connect(PtpTransport.ResponderAddress address, PtpTransport.HostId hostId)
            throws PtpTransport.TransportOperationFailed, PtpTransport.TransportDataError, PtpTransport.TransportIOError, PtpExceptions.PtpProtocolViolation {
        mTransport.connect(address, hostId);
        mEventListener = new EventListener();
        mEventListener.start();
        mDeviceInfo = mTransport.getDeviceInfo();
        mAddress = address;
    }

    /**
     * 打开 PTP 会话（OpenSession），只有会话打开后才能执行 GetStorageIDs 等普通事务。
     */
    public PtpSession openSession()
            throws PtpTransport.TransportOperationFailed, PtpTransport.TransportDataError, PtpTransport.TransportIOError, PtpExceptions.PtpProtocolViolation {
        PtpTransport.Session session = mTransport.openSession();

        PtpSession ptpSession = new PtpSession(this, session);
        mPtpSessions.add(ptpSession);

        return ptpSession;
    }

    protected void onSessionClosed(PtpSession session) {
        mPtpSessions.remove(session);
    }

    public boolean isConnected() {
        return mTransport.isConnected();
    }

    public void close() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation {
        // we're closing - immediately stop listening to events
        mIsClosed = true;
        if (mEventListener != null) mEventListener.interrupt();

        // now close all sessions
        try {
            for (PtpSession session : mPtpSessions) session.close();
            mPtpSessions.clear();
        }

        // finally close the actual connection
        finally {
            mTransport.close();
        }
    }
}
