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

import java.util.HashMap;
import java.util.Map;

/**
 * 定义PTP事件（对象添加、存储变化等），由设备主动推送
 */
public class PtpEvent {

    public static class Error extends PtpEvent {
        protected Exception mException;

        public Error() {
            this(null);
       }

        public Error(Exception e) {
            super(new PtpDataType.EventCode(EVENTCODE_Internal));
            mException = e;
       }
   }

    public final static Map<Integer, String> EVENTCODE_DESCRIPTIONS = new HashMap<>(33);
    public static final int EVENTCODE_Undefined             = 0x4000; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_Undefined             , "Undefined"           );}//未定义	        保留，不实际使用
    public static final int EVENTCODE_CancelTransaction     = 0x4001; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_CancelTransaction     , "CancelTransaction"   );}//取消事务       	当设备主动取消当前正在执行的操作时发送（例如用户按下取消按钮）
    public static final int EVENTCODE_ObjectAdded           = 0x4002; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_ObjectAdded           , "ObjectAdded"         );}//对象已添加	    相机上新增了一个文件（比如拍照完成保存了新照片，或导入了一张新图片）
    public static final int EVENTCODE_ObjectRemoved         = 0x4003; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_ObjectRemoved         , "ObjectRemoved"       );}//对象已删除	    相机上的某个文件被删除了（通过相机本身操作，或通过 PTP 删除）
    public static final int EVENTCODE_StoreAdded            = 0x4004; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_StoreAdded            , "StoreAdded"          );}//存储设备已添加	相机插入了一张新的存储卡（如 SD 卡）
    public static final int EVENTCODE_StoreRemoved          = 0x4005; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_StoreRemoved          , "StoreRemove"         );}//存储设备已移除	相机拔出了存储卡（或卡槽被关闭）
    public static final int EVENTCODE_DevicePropChanged     = 0x4006; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_DevicePropChanged     , "DevicePropChanged"   );}//设备属性已改变	某个相机参数（如 ISO、快门速度、白平衡）被用户手动调了，或者自动变化了
    public static final int EVENTCODE_ObjectInfoChanged     = 0x4007; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_ObjectInfoChanged     , "ObjectInfoChanged"   );}//对象信息已改变	某个文件的元数据（如文件名、保护状态）被修改了
    public static final int EVENTCODE_DeviceInfoChanged     = 0x4008; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_DeviceInfoChanged     , "DeviceInfoChanged"   );}//对象信息已改变	某个文件的元数据（如文件名、保护状态）被修改了
    public static final int EVENTCODE_RequestObjectTransfer = 0x4009; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_RequestObjectTransfer , "RequestObjectTransfer");}//请求对象传输	设备请求电脑发送或接收某个对象（通常是在上传或下载过程中需要协调）
    public static final int EVENTCODE_StoreFull             = 0x400a; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_StoreFull             , "StoreFull"           );}//存储已满	        存储卡空间已用完，无法再保存新文件
    public static final int EVENTCODE_DeviceReset           = 0x400b; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_DeviceReset           , "DeviceReset"         );}//设备已重置	    相机被硬重启或恢复出厂设置
    public static final int EVENTCODE_StorageInfoChanged    = 0x400c; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_StorageInfoChanged    , "StorageInfoChanged"  );}//存储信息已改变	存储卡的总容量或剩余空间发生了变化（比如格式化后）
    public static final int EVENTCODE_CaptureCompleted      = 0x400d; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_CaptureCompleted      , "CaptureCompleted"    );}//捕获已完成	    一次拍照或录像操作已经完成（可能伴随 ObjectAdded 事件）
    public static final int EVENTCODE_UnreportedStatus      = 0x400e; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_UnreportedStatus      , "UnreportedStatus"    );}//未报告状态	    设备有一些未明确分类的状态变化，但未在规范中定义具体含义
    public static final int EVENTCODE_Internal              = 0x40ee; static { PtpEvent.EVENTCODE_DESCRIPTIONS.put(PtpEvent.EVENTCODE_Internal              , "InternalEvent"       );}//内部事件（库自定义）	这不是设备事件，而是库内部用于封装错误或特殊通知的伪事件（如连接错误）

    protected PtpDataType.EventCode mEventCode = new PtpDataType.EventCode(EVENTCODE_Undefined);
    protected PtpDataType.UInt32 mTransactionId = new PtpDataType.UInt32();
    protected long[] mParameters = new long[0];


    public PtpEvent(PtpDataType.EventCode eventCode) {
        this(eventCode, new PtpDataType.UInt32(0xFFFFFFFF), null);
   }

    public PtpEvent(PtpDataType.EventCode eventCode, PtpDataType.UInt32 transactionId) {
        this(eventCode, transactionId, null);
   }

    public PtpEvent(PtpDataType.EventCode eventCode, long[] params) {
        this(eventCode, new PtpDataType.UInt32(0xFFFFFFFF), params);
   }

    public PtpEvent(PtpDataType.EventCode eventCode, PtpDataType.UInt32 transactionId, long[] params) {
        mEventCode = eventCode;
        mTransactionId = transactionId;
        mParameters = params;
   }
}
