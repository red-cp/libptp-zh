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

import com.fimagena.libptp.ptpip.PtpIpConnection;

import java.io.File;
import java.io.FileOutputStream;
import java.net.InetAddress;


/**
 * PTP/PTP-IP 手工示例与测试入口。
 * 运行前需将相机设置为 PTP/IP 模式，并与电脑处于同一网络。
 * 执行流程：建立 PTP/IP 连接 → 打开 PTP 会话 → 获取设备信息 → 查询存储 → 触发拍照。
 */
public class PtpTester {

    private static final short[] guid = new short[]{
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0xff, 0xff, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
    }; //当前电脑的MAC地址，但绝大多数相机不强制校验
    //电脑在相机上显示的名称
    private static final String friendlyName = "MyName.name";


    public static void main(String[] args) throws Exception {
        InetAddress ip = InetAddress.getByName("192.168.1.1");  // 相机ip地址 ap模式
        //InetAddress ip = InetAddress.getByName("192.168.031.009");  // 相机ip地址 STA模式
        if (args.length > 0) ip = InetAddress.getByName(args[0]);

        System.out.print("Initialise/初始化，构造传输层（PTP/IP）: ");
        // 这里的地址默认使用 PTP/IP 端口 15740；构造对象时尚未建立 TCP 连接
        PtpTransport.ResponderAddress address = new PtpIpConnection.PtpIpAddress(ip);
        PtpTransport.HostId hostId = new PtpIpConnection.PtpIpHostId(guid, friendlyName, 1, 1);
        PtpTransport transport = new PtpIpConnection();
        PtpConnection connection = new PtpConnection(transport);
        System.out.println("ok");

        System.out.print("Connect/连接: ");
        // 建立物理连接：PtpIpConnection 完成命令通道和事件通道的 Init 握手；
        // 随后 PtpConnection 通过 TransactionID 为 0 的 GetDeviceInfo 获取并缓存设备信息
        // 注意：GetDeviceInfo 允许在打开会话之前执行
        connection.connect(address, hostId);
        System.out.println("ok");

        System.out.print("OpenSession/打开会话: ");
        // 发送 OpenSession（TransactionID 为 0）建立 PTP 会话；
        // 之后 GetStorageIDs 等普通事务的 TransactionID 从 1 开始递增，且必须先打开会话
        PtpSession session = connection.openSession();
        System.out.println("ok");

        // 相机停在 Nikon STA 主机注册向导时，OperationsSupported 只有基础操作和 0x952B/0x935A
        if (session.supportsOperation(PtpOperation.OPSCODE_Nikon_HostRegistrationPrepare)) {
            System.out.println("检测到相机处于 STA 主机注册向导，开始注册主机:");
            session.registerNikonHost();
            System.out.println("主机注册完成，请重新连接相机后再运行拍照测试");
            try {
                connection.close();
            } catch (Exception ignored) {
                // 注册完成后相机可能会主动断开连接
            }
            return;
        }

        System.out.println("GetDeviceInfo/获取相机基本信息:");
        // 读取连接阶段缓存的 DeviceInfo，此处不会重新发送网络请求
        PtpDataType.DeviceInfoDataSet deviceInfoDataSet = session.getConnection().getDeviceInfo();
        System.out.println(deviceInfoDataSet.toString());

        System.out.println("Initiate capture/触发拍照:");
        // Nikon Z50 II 使用厂商私有操作 0x9207（InitiateCaptureRecInMedia），避免标准 0x100E 导致连接断开
        session.initiateNikonCapture();
        System.out.println("--> success");

        // 拍照完成后退出遥控模式，相机回到传卡模式后再列文件、读元数据和缩略图
        session.exitNikonRemoteControlMode();

        System.out.println("GetStorageIDs/获取存储ID列表:");
        // 会话级操作：每次调用都会发送一次 GetStorageIDs 事务，不缓存结果
        PtpDataType.StorageID[] storageIds = session.getStorageIDs();
        System.out.print(storageIds.length + " IDs: ");
        for (PtpDataType.StorageID storageId : storageIds) System.out.print(storageId.mValue + ", ");
        System.out.println("======");

        //获取每个存储的详细信息
        for (PtpDataType.StorageID storageId : storageIds) {
            System.out.println("GetStorageInfo/获取存储的详细信息: " + storageId.mValue);
            // 会话级操作：对每个存储 ID 发送一次 GetStorageInfo 事务
            PtpDataType.StorageInfoDataSet storageInfo = session.getStorageInfo(storageId);
            System.out.println(storageInfo.toString());
        }

        //获取照片/文件列表（按 JPEG 格式过滤）
        System.out.println("GetObjectHandles/获取特定格式（JPEG）的对象句柄列表: ");
        PtpDataType.ObjectHandle[] objectHandles = session.getObjectHandles(storageIds[0], new PtpDataType.ObjectFormatCode(0x3801));
        System.out.print(objectHandles.length + " handles: ");
        for (PtpDataType.ObjectHandle objectHandle : objectHandles) System.out.print(objectHandle.mValue + ", ");
        System.out.println();

        System.out.println("==== 开始逐个读取 ObjectInfo ====");
        //遍历文件，获取每张照片的元数据
        for (PtpDataType.ObjectHandle objectHandle : objectHandles) {
            System.out.println("GetObjectInfo: " + objectHandle.mValue);
            try {
                PtpDataType.ObjectInfoDataSet objectInfo = session.getObjectInfo(objectHandle);
                System.out.println(objectInfo.toString());
            } catch (Exception e) {
                System.out.println("GetObjectInfo failed: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("==== 开始逐个读取缩略图 ====");
        //获取每个对象的缩略图
        for (PtpDataType.ObjectHandle objectHandle : objectHandles) {
            System.out.println("GetThumb/获取缩略图: " + objectHandle.mValue);
            byte[] thumb = null;
            try {
                thumb = session.getThumb(objectHandle);
            } catch (Exception e) {
                System.out.println("标准 GetThumb 失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                System.out.println("尝试 Nikon 私有 0x9530 GetPartialImage...");
                try {
                    thumb = session.getNikonPreview(objectHandle);
                } catch (Exception e2) {
                    System.out.println("Nikon_GetPartialImage 失败: " + e2.getClass().getSimpleName() + ": " + e2.getMessage());
                }
            }
            if (thumb == null) {
                System.out.println("跳过 " + objectHandle.mValue + "：没有拿到缩略图");
                continue;
            }
            // 保存为文件
            File outFile = new File("thumb_" + objectHandle.mValue + ".jpg");
            FileOutputStream fout = new FileOutputStream(outFile);
            fout.write(thumb);
            fout.close();
            System.out.println("保存缩略图: " + outFile.getAbsolutePath() + " (" + thumb.length + " bytes)");
        }

        //关闭连接：依次关闭 PTP 会话和底层的命令/事件 TCP 通道
        connection.close();
    }
}
