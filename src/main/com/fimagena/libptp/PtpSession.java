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

import java.io.ByteArrayOutputStream;

/**
 * 代表一个PTP会话（逻辑通道），执行具体操作（获取对象、拍照等）
 *
 */
public class PtpSession {

    public interface DataLoadListener {
        void onDataLoaded(long loaded, long expected);
    }

    private PtpConnection mConnection;
    private PtpTransport.Session mSession;


    protected PtpSession(PtpConnection connection, PtpTransport.Session session) {
        mConnection = connection;
        mSession = session;
    }
    // TODO..: check deviceInfo which functions are allowed

    public void close() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation {
        mSession.close();
        mConnection.onSessionClosed(this);
    }

    // -----------------------------------------------------------------------------------------
    // PTP transaction
    // TODO: asynchronous requests should return transactionID as well

    public PtpConnection getConnection() {
        return mConnection;
    }

    /**
     * 获取存储 ID 列表（GetStorageIDs）。
     * 属于会话级操作，每次调用都会发送真实事务，不缓存结果。
     */
    public PtpDataType.StorageID[] getStorageIDs() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Response response = mSession.executeTransaction(PtpOperation.createRequest(PtpOperation.OPSCODE_GetStorageIDs));
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetStorageIds", response.getResponseCode());
        return ((PtpDataType.StorageIdArray) response.getData()).mArrayData;
    }

    public PtpDataType.StorageInfoDataSet getStorageInfo(PtpDataType.StorageID storageId) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetStorageInfo);
        request.mParameters = new long[]{storageId.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetStorageInfo", response.getResponseCode());
        return (PtpDataType.StorageInfoDataSet) response.getData();
    }

    public long getNumObjects(PtpDataType.StorageID storageId) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getNumObjects(storageId, new PtpDataType.ObjectFormatCode(), new PtpDataType.ObjectHandle());
    }

    public long getNumObjects(PtpDataType.StorageID storageId, PtpDataType.ObjectHandle associationHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getNumObjects(storageId, new PtpDataType.ObjectFormatCode(), associationHandle);
    }

    public long getNumObjects(PtpDataType.StorageID storageId, PtpDataType.ObjectFormatCode objectFormat) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getNumObjects(storageId, objectFormat, new PtpDataType.ObjectHandle());
    }

    public long getNumObjects(PtpDataType.StorageID storageId, PtpDataType.ObjectFormatCode objectFormat, PtpDataType.ObjectHandle associationHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetNumObjects);
        request.mParameters = new long[]{storageId.mValue, objectFormat.mValue, associationHandle.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetNumObjects", response.getResponseCode());
        return response.mParameters[0];
    }

    public PtpDataType.ObjectHandle[] getObjectHandles(PtpDataType.StorageID storageId) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getObjectHandles(storageId, new PtpDataType.ObjectFormatCode(), new PtpDataType.ObjectHandle());
    }

    public PtpDataType.ObjectHandle[] getObjectHandles(PtpDataType.StorageID storageId, PtpDataType.ObjectHandle associationHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getObjectHandles(storageId, new PtpDataType.ObjectFormatCode(), associationHandle);
    }

    public PtpDataType.ObjectHandle[] getObjectHandles(PtpDataType.StorageID storageId, PtpDataType.ObjectFormatCode objectFormat) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getObjectHandles(storageId, objectFormat, new PtpDataType.ObjectHandle());
    }

    public PtpDataType.ObjectHandle[] getObjectHandles(PtpDataType.StorageID storageId, PtpDataType.ObjectFormatCode objectFormat, PtpDataType.ObjectHandle associationHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetObjectHandles);
        request.mParameters = new long[]{storageId.mValue, objectFormat.mValue, associationHandle.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetObjectHandles", response.getResponseCode());
        return ((PtpDataType.ObjectHandleArray) response.getData()).mArrayData;
    }

    public PtpDataType.ObjectInfoDataSet getObjectInfo(PtpDataType.ObjectHandle objectHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetObjectInfo);
        request.mParameters = new long[]{objectHandle.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetObjectInfo", response.getResponseCode());
        return (PtpDataType.ObjectInfoDataSet) response.getData();
    }

    public byte[] getObject(PtpDataType.ObjectHandle objectHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getObject(objectHandle, null);
    }

    public byte[] getObject(PtpDataType.ObjectHandle objectHandle, final DataLoadListener listener) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetObject);
        request.mParameters = new long[]{objectHandle.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request, listener == null ? null : new PtpTransport.Session.DataLoadListener() {
            @Override
            public void onDataLoaded(PtpOperation.Request request, long loaded, long expected) {
                listener.onDataLoaded(loaded, expected);
            }
        });
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetObject", response.getResponseCode());
        return ((PtpDataType.Object) response.getData()).mObject;
    }

    // FIXME: need to check for IMAGE, since (Sony) camera might stop otherwise...
    public byte[] getThumb(PtpDataType.ObjectHandle objectHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        return getThumb(objectHandle, null);
    }

    public byte[] getThumb(PtpDataType.ObjectHandle objectHandle, final DataLoadListener listener) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_GetThumb);
        request.mParameters = new long[]{objectHandle.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request, listener == null ? null : new PtpTransport.Session.DataLoadListener() {
            @Override
            public void onDataLoaded(PtpOperation.Request request, long loaded, long expected) {
                listener.onDataLoaded(loaded, expected);
            }
        });
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("GetThumb", response.getResponseCode());
        return ((PtpDataType.Object) response.getData()).mObject;
    }

    public void initiateCapture() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        initiateCapture(new PtpDataType.StorageID(0), new PtpDataType.ObjectFormatCode(0));
    }

    public void initiateCapture(PtpDataType.StorageID storageID, PtpDataType.ObjectFormatCode objectFormatCode) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_InitiateCapture);
        request.mParameters = new long[]{storageID.mValue, objectFormatCode.mValue};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("InitiateCapture", response.getResponseCode());
    }

    /**
     * 查询设备在 DeviceInfo 里声明是否支持某个操作码。
     */
    public boolean supportsOperation(int operationCode) {
        PtpDataType.DeviceInfoDataSet info = mConnection.getDeviceInfo();
        if (info == null || info.mOperationsSupported == null) return false;
        for (PtpDataType.OperationCode code : info.mOperationsSupported.mArrayData)
            if (code.mValue == operationCode) return true;
        return false;
    }

    /**
     * Nikon STA 主机注册：0x952B 预备 -> 等待约 8.5 秒 -> 0x935A(0x2001) 确认。
     * 相机处于「WiFi 连接（STA mode）/ 连接至 PC」向导时才能执行。
     */
    public void registerNikonHost() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request prepare = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_HostRegistrationPrepare);
        PtpOperation.Response prepareResponse = mSession.executeTransaction(prepare);
        prepareResponse.validate();
        if (!prepareResponse.isSuccess())
            throw new PtpExceptions.OperationFailed("Nikon_HostRegistrationPrepare", prepareResponse.getResponseCode());

        sleep(8500);

        PtpOperation.Response confirmResponse = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            PtpOperation.Request confirm = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_HostRegistrationConfirm);
            confirm.mParameters = new long[]{0x2001};
            confirmResponse = mSession.executeTransaction(confirm);
            confirmResponse.validate();
            if (confirmResponse.isSuccess()) return;
            if (attempt < 2) sleep(1500);
        }
        throw new PtpExceptions.OperationFailed("Nikon_HostRegistrationConfirm", confirmResponse.getResponseCode());
    }

    /**
     * Nikon STA 模式下的缩略图/预览读取（0x9530 GetPartialImage）。
     * STA「连接到电脑」模式会锁住标准 GetThumb/GetObjectInfo，这里改用私有分段读。
     */
    public byte[] getNikonPreview(PtpDataType.ObjectHandle objectHandle) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        for (int type = 0; type < 2; type++) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            long total = -1;
            boolean failed = false;
            while (total < 0 || out.size() < total) {
                PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_GetPartialImage);
                request.mParameters = new long[]{objectHandle.mValue, type, out.size(), 10240};
                PtpOperation.Response response = mSession.executeTransaction(request);
                response.validate();
                if (!response.isSuccess()) {
                    failed = true;
                    break;
                }
                byte[] chunk = ((PtpDataType.Object) response.getData()).mObject;
                if (chunk.length == 0) {
                    failed = true;
                    break;
                }
                if (total < 0) {
                    long[] params = response.getParameters();
                    total = params.length > 1 ? params[1] & 0xFFFFFFFFL : chunk.length;
                    if (total <= 0 || total > 32L * 1024 * 1024) {
                        failed = true;
                        break;
                    }
                }
                out.write(chunk, 0, chunk.length);
            }
            if (!failed) {
                byte[] data = out.toByteArray();
                if (data.length >= 2 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8) {
                    System.out.println("Nikon_GetPartialImage ok: type=" + type + ", bytes=" + data.length);
                    return data;
                }
            }
            System.out.println("Nikon_GetPartialImage type=" + type + " failed");
        }
        throw new PtpExceptions.OperationFailed("Nikon_GetPartialImage", PtpOperation.RSPCODE_AccessDenied);
    }

    /**
     * 退出 Nikon 遥控应用模式，让存储卡重新可访问（0x9435(0)）。
     */
    public void exitNikonRemoteControlMode() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_ChangeApplicationMode);
        request.mParameters = new long[]{0};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess() && response.getResponseCode() != PtpOperation.RSPCODE_OperationNotSupported)
            throw new PtpExceptions.OperationFailed("Nikon_ChangeApplicationMode", response.getResponseCode());
        // 退出机身控制/遥控模式，恢复正常的存储卡访问
        PtpOperation.Request cameraMode = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_SetControlMode);
        cameraMode.mParameters = new long[]{0};
        PtpOperation.Response cameraModeResponse = mSession.executeTransaction(cameraMode);
        cameraModeResponse.validate();
        sleep(500);
        nikonWaitReady();
    }

    /**
     * Nikon 私有操作 ChangeCameraMode（0x90C2），参数 1 表示进入机身控制/遥控模式。
     * 部分 Z 系列机型只有在控制模式下才允许拍照，否则会直接断开 PTP/IP 连接。
     */
    public void enterNikonRemoteControlMode() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_SetControlMode);
        request.mParameters = new long[]{1};
        PtpOperation.Response response = mSession.executeTransaction(request);
        response.validate();
        if (!response.isSuccess() && response.getResponseCode() != PtpOperation.RSPCODE_Nikon_ChangeCameraModeFailed)
            throw new PtpExceptions.OperationFailed("Nikon_SetControlMode", response.getResponseCode());
        sleep(500);
        nikonWaitReady();
    }

    /**
     * Nikon 私有拍照操作 InitiateCaptureRecInMedia（0x9207）。
     * Z50 II 等机型用 0x9207(0xFFFFFFFF, 0) 拍照，比标准 0x100E 更稳定；
     * 部分机身只接受一个参数，会返回 ParameterNotSupported，此时用 0xFFFFFFFF 再试一次。
     */
    public void initiateNikonCapture() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        nikonWaitReady();
        PtpOperation.Response response = executeNikonCapture(new long[]{0xFFFFFFFFL, 0});
        if (response.getResponseCode() == PtpOperation.RSPCODE_ParameterNotSupported) {
            response = executeNikonCapture(new long[]{0xFFFFFFFFL});
            response.validate();
        }
        if (!response.isSuccess())
            throw new PtpExceptions.OperationFailed("Nikon_InitiateCaptureRecInMedia", response.getResponseCode());
    }

    private PtpOperation.Response executeNikonCapture(long[] parameters) throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        PtpOperation.Response response = null;
        for (int attempt = 0; attempt < 4; attempt++) {
            PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_InitiateCaptureRecInMedia);
            request.mParameters = parameters;
            response = mSession.executeTransaction(request);
            response.validate();
            int code = response.getResponseCode();
            if (code != PtpOperation.RSPCODE_DeviceBusy && code != PtpOperation.RSPCODE_Nikon_InvalidStatus) return response;
            sleep(500);
        }
        return response;
    }

    private void nikonWaitReady() throws PtpTransport.TransportError, PtpExceptions.PtpProtocolViolation, PtpExceptions.OperationFailed {
        for (int i = 0; i < 40; i++) {
            PtpOperation.Request request = PtpOperation.createRequest(PtpOperation.OPSCODE_Nikon_DeviceReady);
            PtpOperation.Response response = mSession.executeTransaction(request);
            response.validate();
            if (response.isSuccess()) return;
            int code = response.getResponseCode();
            if (code != PtpOperation.RSPCODE_DeviceBusy && code != PtpOperation.RSPCODE_Nikon_InvalidStatus)
                throw new PtpExceptions.OperationFailed("Nikon_DeviceReady", code);
            sleep(250);
        }
        throw new PtpExceptions.OperationFailed("Nikon_DeviceReady", PtpOperation.RSPCODE_DeviceBusy);
    }

    private void sleep(long millis) throws PtpExceptions.OperationFailed {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PtpExceptions.OperationFailed("Nikon_Sleep", PtpOperation.RSPCODE_DeviceBusy);
        }
    }

/*      public void deleteObject() {}
    public void sendObjectInfo() {}
    public void sendObject() {}
    public void initiateCapture() {}
    public void formatStore() {}
    public void resetDevice() {}
    public void selfTest() {}
    public void setObjectProtection() {}
    public void powerDown() {}
    public void getDevicePropDesc() {}
    public void getDevicePropValue() {}
    public void setDevicePropValue() {}
    public void resetDevicePropValue() {}
    public void terminateOpenCapture() {}
    public void moveObject() {}
    public void copyObject() {}
    public void getPartialObject() {} */
}
