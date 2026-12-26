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
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 定义所有PTP操作码、请求/响应的数据结构及验证规则
 */
public class PtpOperation {

    private final static Logger LOG = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    static {LOG.setLevel(Level.ALL);}

    // ---------------------------------------------------------------------------------------------
    // Operation codes
    // 操作码
    // 0x1000 ~ 0x1FFF  标准 PTP 操作（PTP 协议原生定义）
    // 0x2000 ~ 0x2FFF  标准响应码
    // 0x9000 ~ 0x9FFF
    // 0x9200 ~ 0x92FF
    // 0x9400 ~ 0x94FF	厂商自定义操作（Vendor-Specific）

    public final static Map<Integer, String> OPSCODE_DESCRIPTIONS = new HashMap<>(86);

    public static final int OPSCODE_Undefined               = 0x1000; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Undefined             , "Undefined"           );}//未定义	        无效指令，不使用
    public static final int OPSCODE_GetDeviceInfo           = 0x1001; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetDeviceInfo         , "GetDeviceInfo"       );}//获取设备信息	读取相机型号、固件、支持的功能列表（最基础）
    public static final int OPSCODE_OpenSession             = 0x1002; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_OpenSession           , "OpenSession"         );}//打开会话	    建立逻辑会话，获取操作权限
    public static final int OPSCODE_CloseSession            = 0x1003; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_CloseSession          , "CloseSession"        );}//关闭会话	    释放会话资源
    public static final int OPSCODE_GetStorageIDs           = 0x1004; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetStorageIDs         , "GetStorageIDs"       );}//获取存储ID列表	列举相机内有几张卡/内置存储
    public static final int OPSCODE_GetStorageInfo          = 0x1005; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetStorageInfo        , "GetStorageInfo"      );}//获取存储信息	读取某张卡的总容量、剩余空间、文件系统
    public static final int OPSCODE_GetNumObjects           = 0x1006; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetNumObjects         , "GetNumObjects"       );}//获取对象数量	统计某个文件夹/卡内有多少个文件
    public static final int OPSCODE_GetObjectHandles        = 0x1007; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetObjectHandles      , "GetObjectHandles"    );}//获取对象句柄列表	枚举所有文件的唯一 ID（句柄）
    public static final int OPSCODE_GetObjectInfo           = 0x1008; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetObjectInfo         , "GetObjectInfo"       );}//获取对象信息	读取某个文件的元数据（文件名、大小、拍摄日期）
    public static final int OPSCODE_GetObject               = 0x1009; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetObject             , "GetObject"           );}//获取对象（文件）	下载照片/视频的原始二进制数据
    public static final int OPSCODE_GetThumb                = 0x100a; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetThumb              , "GetThumb"            );}//获取缩略图	    仅下载文件的预览图（通常较小，速度快）
    public static final int OPSCODE_DeleteObject            = 0x100b; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_DeleteObject          , "DeleteObject"        );}//删除对象	    删除相机上的文件
    public static final int OPSCODE_SendObjectInfo          = 0x100c; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_SendObjectInfo        , "SendObjectInfo"      );}//发送对象信息	上传文件前，先告知相机文件的元数据
    public static final int OPSCODE_SendObject              = 0x100d; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_SendObject            , "SendObject"          );}//发送对象（上传）	将电脑上的文件数据发送给相机
    public static final int OPSCODE_InitiateCapture         = 0x100e; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_InitiateCapture       , "InitiateCapture"     );}//启动捕获（拍照）	触发相机快门拍照（无预览模式）
    public static final int OPSCODE_FormatStore             = 0x100f; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_FormatStore           , "FormatStore"         );}//格式化存储	    格式化存储卡（会清空所有数据）
    public static final int OPSCODE_ResetDevice             = 0x1010; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_ResetDevice           , "ResetDevice"         );}//重置设备	    软重启相机
    public static final int OPSCODE_SelfTest                = 0x1011; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_SelfTest              , "SelfTest"            );}//自检	        触发相机硬件自诊断
    public static final int OPSCODE_SetObjectProtection     = 0x1012; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_SetObjectProtection   , "SetObjectProtection" );}//设置对象保护	锁定文件，防止误删
    public static final int OPSCODE_PowerDown               = 0x1013; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_PowerDown             , "PowerDown"           );}//关机	        关闭相机电源
    public static final int OPSCODE_GetDevicePropDesc       = 0x1014; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetDevicePropDesc     , "GetDevicePropDesc"   );}//获取设备属性描述	询问某个参数（如ISO）的合法范围
    public static final int OPSCODE_GetDevicePropValue      = 0x1015; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetDevicePropValue    , "GetDevicePropValue"  );}//获取设备属性值	读取当前参数值（如当前ISO是多少）
    public static final int OPSCODE_SetDevicePropValue      = 0x1016; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_SetDevicePropValue    , "SetDevicePropValue"  );}//设置设备属性值	修改参数（如手动设定ISO为800）
    public static final int OPSCODE_ResetDevicePropValue    = 0x1017; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_ResetDevicePropValue  , "ResetDevicePropValue");}//重置设备属性值	将参数恢复为出厂/自动默认值
    public static final int OPSCODE_TerminateOpenCapture    = 0x1018; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_TerminateOpenCapture  , "TerminateOpenCapture");}//终止开放捕获	结束实时取景/连拍模式
    public static final int OPSCODE_MoveObject              = 0x1019; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_MoveObject            , "MoveObject"          );}//移动对象	    将文件从一个文件夹移动到另一个
    public static final int OPSCODE_CopyObject              = 0x101a; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_CopyObject            , "CopyObject"          );}//复制对象	    复制文件
    public static final int OPSCODE_GetPartialObject        = 0x101b; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_GetPartialObject      , "GetPartialObject"    );}//获取部分对象	断点续传/分块下载大文件
    public static final int OPSCODE_InitiateOpenCapture     = 0x101c; static {OPSCODE_DESCRIPTIONS.put(OPSCODE_InitiateOpenCapture   , "InitiateOpenCapture" );}//启动开放捕获	进入实时取景模式（屏幕上看到取景画面）
    // Nikon 扩展操作码
    public static final int OPSCODE_Nikon_GetFileInfoInBlock        = 0x9011;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetFileInfoInBlock          , "Nikon_GetFileInfoInBlock"        );}//块方式获取文件信息	    批量获取多个文件的信息（减少交互次数）
    public static final int OPSCODE_Nikon_InitiateCaptureRecInSdram = 0x90C0;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_InitiateCaptureRecInSdram   , "Nikon_InitiateCaptureRecInSdram" );}//启动捕获至SDRAM      拍照，仅将图像保存在相机内存中，用于后续预览或下载（不写卡）
    public static final int OPSCODE_Nikon_AfDrive                   = 0x90C1;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_AfDrive                     , "Nikon_AfDrive"                   );}//自动对焦驱动	        触发相机执行一次自动对焦操作
    public static final int OPSCODE_Nikon_SetControlMode            = 0x90C2;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_SetControlMode              , "Nikon_SetControlMode"            );}//设置控制模式	        切换相机的操作模式（如从拍照模式切换为视频模式或实时取景模式）
    public static final int OPSCODE_Nikon_GetLargeThumb             = 0x90C4;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetLargeThumb               , "Nikon_GetLargeThumb"             );}//获取大尺寸缩略图	    获取比标准缩略图更大（更清晰）的预览图
    public static final int OPSCODE_Nikon_CheckEvent                = 0x90C7;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_CheckEvent                  , "Nikon_CheckEvent "               );}//检查事件	            查询相机是否有新事件（如对焦完成、存储卡变化等），类似轮询
    public static final int OPSCODE_Nikon_DeviceReady               = 0x90C8;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_DeviceReady                 , "Nikon_DeviceReady "              );}//设备就绪	            询问相机是否已准备好执行下一个操作（避免冲突）
    public static final int OPSCODE_Nikon_AfAndCaptureInSdram       = 0x90cb;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_AfAndCaptureInSdram         , "Nikon_AfAndCaptureInSdram"       );}//AF并捕获至SDRAM	    执行自动对焦并拍摄，图像数据暂存于内存（不写入存储卡）
    public static final int OPSCODE_Nikon_GetPreviewImg             = 0x9200;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetPreviewImg               , "Nikon_GetPreviewImg"             );}//获取预览图像	        获取当前取景画面的预览图（通常为小尺寸 JPEG）
    public static final int OPSCODE_Nikon_StartLiveView             = 0x9201;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_StartLiveView               , "Nikon_StartLiveView"             );}//启动实时取景	        开启实时取景模式，使相机开始连续传输取景画面
    public static final int OPSCODE_Nikon_EndLiveView               = 0x9202;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_EndLiveView                 , "Nikon_EndLiveView"               );}//结束实时取景	        关闭实时取景模式，退出预览状态
    public static final int OPSCODE_Nikon_GetLiveViewImage          = 0x9203;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetLiveViewImage            , "Nikon_GetLiveViewImage"          );}//获取实时取景图像	    获取一帧实时取景画面（可用于 PC 端显示）
    public static final int OPSCODE_Nikon_MfDrive                   = 0x9204;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_MfDrive                     , "Nikon_MfDrive"                   );}//手动对焦驱动	        控制镜头手动对焦环的移动（步进控制）
    public static final int OPSCODE_Nikon_ChangeAfArea              = 0x9205;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_ChangeAfArea                , "Nikon_ChangeAfArea"              );}//改变对焦区域	        切换对焦点的位置（如从中心移到边缘）
    public static final int OPSCODE_Nikon_AfDriveCancel             = 0x9206;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_AfDriveCancel               , "Nikon_AfDriveCancel"             );}//取消自动对焦	        中止正在进行的自动对焦过程
    public static final int OPSCODE_Nikon_InitiateCaptureRecInMedia = 0x9207;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_InitiateCaptureRecInMedia   , "Nikon_InitiateCaptureRecInMedia" );}//启动捕获并保存至介质	触发拍照，并将照片直接保存到存储卡（类似于按下快门）
    public static final int OPSCODE_Nikon_StartMovieRecInCard       = 0x920a;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_StartMovieRecInCard         , "Nikon_StartMovieRecInCard"       );}//开始录像至存储卡	    开始录制视频，并直接保存到 SD 卡
    public static final int OPSCODE_Nikon_EndMovieRec               = 0x920b;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_EndMovieRec                 , "Nikon_EndMovieRec"               );}//结束录像	            停止当前视频录制
    public static final int OPSCODE_Nikon_TerminateCapture          = 0x920c;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_TerminateCapture            , "Nikon_TerminateCapture"          );}//终止捕获	            强制中止正在进行的拍照或录像过程
    public static final int OPSCODE_Nikon_GetPartialObjectHiSpeed   = 0x9400;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetPartialObjectHiSpeed     , "Nikon_GetPartialObjectHiSpeed"   );}//高速部分对象获取	    以高速分块方式下载大文件（用于大视频传输）
    public static final int OPSCODE_Nikon_HostRegistrationPrepare   = 0x952B;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_HostRegistrationPrepare   , "Nikon_HostRegistrationPrepare"   );}//主机注册预备	STA 模式首次连接时注册本机
    public static final int OPSCODE_Nikon_HostRegistrationConfirm   = 0x935A;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_HostRegistrationConfirm   , "Nikon_HostRegistrationConfirm"   );}//主机注册确认	确认注册并让相机记住本机
    public static final int OPSCODE_Nikon_ChangeApplicationMode     = 0x9435;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_ChangeApplicationMode     , "Nikon_ChangeApplicationMode"     );}//切换应用模式	0=退出遥控模式，1=进入遥控模式
    public static final int OPSCODE_Nikon_GetPartialImage            = 0x9530;static {OPSCODE_DESCRIPTIONS.put(OPSCODE_Nikon_GetPartialImage            , "Nikon_GetPartialImage"            );}//获取预览图	STA 模式下获取相机生成的预览 JPEG
    // Canon 扩展操作码
    public static final int OPSCODE_Canon_GetPartialObjectInfo      = 0x9001; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetPartialObjectInfo      , "Canon_GetPartialObjectInfo"      ); } // 获取部分对象信息（分块下载元数据）
    public static final int OPSCODE_Canon_StartShootingMode         = 0x9008; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_StartShootingMode         , "Canon_StartShootingMode"         ); } // 开始拍摄模式（进入遥控拍摄状态）
    public static final int OPSCODE_Canon_EndShootingMode           = 0x9009; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_EndShootingMode           , "Canon_EndShootingMode"           ); } // 结束拍摄模式（退出遥控拍摄）
    public static final int OPSCODE_Canon_CheckEvent                = 0x9013; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_CheckEvent                , "Canon_CheckEvent"                ); } // 检查事件（轮询设备状态变化）
    public static final int OPSCODE_Canon_902F                      = 0x902f; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_902F                      , "Canon_902F"                      ); } // 未知功能（保留，0x902F）
    public static final int OPSCODE_Canon_GetStorageIDs             = 0x9101; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetStorageIDs             , "Canon_GetStorageIDs"             ); } // 获取存储ID列表（枚举存储介质）
    public static final int OPSCODE_Canon_GetStorageInfo            = 0x9102; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetStorageInfo            , "Canon_GetStorageInfo"            ); } // 获取存储信息（容量、剩余空间等）
    public static final int OPSCODE_Canon_GetObjectInfo             = 0x9103; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetObjectInfo             , "Canon_GetObjectInfo"             ); } // 获取对象信息（文件元数据）
    public static final int OPSCODE_Canon_GetObjectInfoEx           = 0x9109; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetObjectInfoEx           , "Canon_GetObjectInfoEx"           ); } // 获取扩展对象信息（含更多字段）
    public static final int OPSCODE_Canon_GetThumbEx                = 0x910a; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetThumbEx                , "Canon_GetThumbEx"                ); } // 获取扩展缩略图（较大尺寸预览）
    public static final int OPSCODE_Canon_Capture                   = 0x910f; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_Capture                   , "Canon_Capture"                   ); } // 触发拍照（标准快门释放）
    public static final int OPSCODE_Canon_SetDevicePropValue        = 0x9110; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetDevicePropValue        , "Canon_SetDevicePropValue"        ); } // 设置设备属性值（如ISO、白平衡）
    public static final int OPSCODE_Canon_SetRemoteMode             = 0x9114; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetRemoteMode             , "Canon_SetRemoteMode"             ); } // 设置远程模式（启用/禁用遥控）
    public static final int OPSCODE_Canon_SetEventMode              = 0x9115; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetEventMode              , "Canon_SetEventMode"              ); } // 设置事件模式（配置事件通知方式）
    public static final int OPSCODE_Canon_GetEvent                  = 0x9116; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetEvent                  , "Canon_GetEvent"                  ); } // 获取事件（主动拉取设备事件）
    public static final int OPSCODE_Canon_PCHDDCapacity             = 0x911A; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_PCHDDCapacity             , "Canon_PCHDDCapacity"             ); } // 获取PC硬盘容量（用于图片存储目标）
    public static final int OPSCODE_Canon_ResetUILock               = 0x911C; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_ResetUILock               , "Canon_ResetUILock"               ); } // 重置UI锁定（解除屏幕锁定状态）
    public static final int OPSCODE_Canon_KeepDeviceOn              = 0x911D; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_KeepDeviceOn              , "Canon_KeepDeviceOn"              ); } // 保持设备唤醒（防止自动休眠）
    public static final int OPSCODE_Canon_BulbStart                 = 0x9125; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_BulbStart                 , "Canon_BulbStart"                 ); } // B门开始（长曝光启动）
    public static final int OPSCODE_Canon_BulbEnd                   = 0x9126; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_BulbEnd                   , "Canon_BulbEnd"                   ); } // B门结束（长曝光停止）
    public static final int OPSCODE_Canon_GetDevicePropValue        = 0x9127; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetDevicePropValue        , "Canon_GetDevicePropValue"        ); } // 获取设备属性值（读取当前参数）
    public static final int OPSCODE_Canon_RemoteReleaseOn           = 0x9128; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_RemoteReleaseOn           , "Canon_RemoteReleaseOn"           ); } // 远程释放开启（半按快门）
    public static final int OPSCODE_Canon_RemoteReleaseOff          = 0x9129; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_RemoteReleaseOff          , "Canon_RemoteReleaseOff"          ); } // 远程释放关闭（松开快门）
    public static final int OPSCODE_Canon_GetCTGInfo                = 0x9135; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetCTGInfo                , "Canon_GetCTGInfo"                ); } // 获取CTG信息（Canon图像传输协议扩展）
    public static final int OPSCODE_Canon_SetRequestOLCInfoGroup    = 0x913D; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetRequestOLCInfoGroup    , "Canon_SetRequestOLCInfoGroup"    ); } // 请求OLC信息组（光学水平控制数据）
    public static final int OPSCODE_Canon_SetRequestRollingPitchingLevel = 0x913E; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetRequestRollingPitchingLevel, "Canon_SetRequestRollingPitchingLevel"); } // 请求滚动/俯仰水平数据（陀螺仪信息）
    public static final int OPSCODE_Canon_SetRating                 = 0x9140; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetRating                 , "Canon_SetRating"                 ); } // 设置评分（星级评价）
    public static final int OPSCODE_Canon_GetViewfinderData         = 0x9153; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetViewfinderData         , "Canon_GetViewfinderData"         ); } // 获取取景器数据（实时预览图像）
    public static final int OPSCODE_Canon_DoAf                      = 0x9154; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_DoAf                      , "Canon_DoAf"                      ); } // 执行自动对焦（AF触发）
    public static final int OPSCODE_Canon_DriveLens                 = 0x9155; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_DriveLens                 , "Canon_DriveLens"                 ); } // 驱动镜头（控制对焦环步进）
    public static final int OPSCODE_Canon_Zoom                      = 0x9158; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_Zoom                      , "Canon_Zoom"                      ); } // 变焦控制（步进变焦）
    public static final int OPSCODE_Canon_ZoomPosition              = 0x9159; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_ZoomPosition              , "Canon_ZoomPosition"              ); } // 获取变焦位置（当前焦距值）
    public static final int OPSCODE_Canon_SetLiveAfFrame            = 0x915A; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_SetLiveAfFrame            , "Canon_SetLiveAfFrame"            ); } // 设置实时AF框（对焦区域选择）
    public static final int OPSCODE_Canon_AfCancel                  = 0x9160; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_AfCancel                  , "Canon_AfCancel"                  ); } // 取消自动对焦（中断AF过程）
    public static final int OPSCODE_Canon_GetObjectInfoEx64         = 0x9173; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_GetObjectInfoEx64         , "Canon_GetObjectInfoEx64"         ); } // 获取64位扩展对象信息（处理大文件）
    public static final int OPSCODE_Canon_RequestGetEvent           = 0xC101; static { OPSCODE_DESCRIPTIONS.put(OPSCODE_Canon_RequestGetEvent           , "Canon_RequestGetEvent"           ); } // 请求获取事件（主动拉取事件队列）

    public final static Map<Integer, String> RSPCODE_DESCRIPTIONS = new HashMap<>(51);

    public static final int RSPCODE_Undefined               = 0x2000; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Undefined                 , "Undefined"               );}//未定义	无效响应，表示出现了无法归类的错误
    public static final int RSPCODE_OK                      = 0x2001; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_OK                        , "OK"                      );}//成功	操作完全成功，一切正常
    public static final int RSPCODE_GeneralError            = 0x2002; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_GeneralError              , "GeneralError"            );}//通用错误	执行失败，但没有具体原因
    public static final int RSPCODE_SessionNotOpen          = 0x2003; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_SessionNotOpen            , "SessionNotOpen"          );}//会话未打开	你没有先调用 OpenSession 就直接发指令了
    public static final int RSPCODE_InvalidTransactionID    = 0x2004; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidTransactionID      , "InvalidTransactionID"    );}//无效事务ID	请求包里的序列号对不上，通信乱了
    public static final int RSPCODE_OperationNotSupported   = 0x2005; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_OperationNotSupported     , "OperationNotSupported"   );}//操作不支持	相机不支持该指令（比如发 FormatStore 给没有存储卡的设备）
    public static final int RSPCODE_ParameterNotSupported   = 0x2006; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_ParameterNotSupported     , "ParameterNotSupported"   );}//参数不支持	你指令参数写错了（例如给了不存在的存储ID）
    public static final int RSPCODE_IncompleteTransfer      = 0x2007; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_IncompleteTransfer        , "IncompleteTransfer"      );}//传输不完整	文件上传/下载过程中断，数据没收完
    public static final int RSPCODE_InvalidStorageID        = 0x2008; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidStorageID          , "InvalidStorageID"        );}//无效存储ID	你指定的存储卡ID不存在
    public static final int RSPCODE_InvalidObjectHandle     = 0x2009; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidObjectHandle       , "InvalidObjectHandle"     );}//无效对象句柄	你指定的文件ID不存在或已被删除
    public static final int RSPCODE_DevicePropNotSupported  = 0x200A; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_DevicePropNotSupported    , "DevicePropNotSupported"  );}//设备属性不支持	你想读/写的某个参数（如白平衡），相机不支持
    public static final int RSPCODE_InvalidObjectFormatCode = 0x200B; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidObjectFormatCode   , "InvalidObjectFormatCode" );}//无效对象格式码	指定的文件格式（如 RAW）相机不识别
    public static final int RSPCODE_StoreFull               = 0x200C; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_StoreFull                 , "StoreFull"               );}//存储已满	存储卡剩余空间不足，无法保存文件
    public static final int RSPCODE_ObjectWriteProtected    = 0x200D; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_ObjectWriteProtected      , "ObjectWriteProtected"    );}//对象写保护	该文件被锁定，无法删除或覆盖
    public static final int RSPCODE_StoreReadOnly           = 0x200E; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_StoreReadOnly             , "StoreReadOnly"           );}//存储只读	存储卡物理写保护开关打开了，无法写入
    public static final int RSPCODE_AccessDenied            = 0x200F; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_AccessDenied              , "AccessDenied"            );}//访问被拒绝	权限不足（例如尝试删除系统保护文件）
    public static final int RSPCODE_NoThumbnailPresent      = 0x2010; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_NoThumbnailPresent        , "NoThumbNailPresent"      );}//无缩略图	该文件没有缩略图（无法调用 GetThumb）
    public static final int RSPCODE_SelfTestFailed          = 0x2011; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_SelfTestFailed            , "SelfTestFailed"          );}//自检失败	相机硬件自检未通过
    public static final int RSPCODE_PartialDeletion         = 0x2012; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_PartialDeletion           , "PartialDeletion"         );}//部分删除	删除操作只删掉了一部分文件（极少见）
    public static final int RSPCODE_StoreNotAvailable       = 0x2013; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_StoreNotAvailable         , "StoreNotAvailable"       );}//存储不可用	存储卡拔出或损坏，无法访问
    public static final int RSPCODE_SpecificationByFormatUnsupported = 0x2014; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_SpecificationByFormatUnsupported, "SpecificationByFormatUnsupported");}//你在查询时带了格式参数，但相机不支持这种过滤方式
    public static final int RSPCODE_NoValidObjectInfo       = 0x2015; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_NoValidObjectInfo         , "NoValidObjectInfo"       );}//无有效对象信息	上传文件时，提供的元数据不对
    public static final int RSPCODE_InvalidCodeFormat       = 0x2016; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidCodeFormat         , "InvalidCodeFormat"       );}//无效代码格式	厂商自定义的代码格式有误
    public static final int RSPCODE_UnknownVendorCode       = 0x2017; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_UnknownVendorCode         , "UnknownVendorCode"       );}//未知供应商代码	遇到了未知的厂商扩展指令
    public static final int RSPCODE_CaptureAlreadyTerminated= 0x2018; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_CaptureAlreadyTerminated, "CaptureAlreadyTerminated");}//捕获已终止	你试图关掉一个已经关闭的实时取景
    public static final int RSPCODE_DeviceBusy              = 0x2019; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_DeviceBusy                , "DeviceBusy"              );}//设备忙	相机正在处理其他任务（如写卡），请稍后再试
    public static final int RSPCODE_InvalidParentObject     = 0x201A; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidParentObject       , "InvalidParentObject"     );}//无效父对象	移动文件时指定的目标目录不存在
    public static final int RSPCODE_InvalidDevicePropFormat = 0x201B; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidDevicePropFormat   , "InvalidDevicePropFormat" );}//无效设备属性格式	设置属性时，数据类型不匹配
    public static final int RSPCODE_InvalidDevicePropValue  = 0x201C; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidDevicePropValue    , "InvalidDevicePropValue"  );}//无效设备属性值	参数值超出范围（如把ISO设为1亿）
    public static final int RSPCODE_InvalidParameter        = 0x201D; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_InvalidParameter          , "InvalidParameters"       );}//无效参数	泛指参数列表格式错误
    public static final int RSPCODE_SessionAlreadyOpen      = 0x201E; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_SessionAlreadyOpen        , "SessionAlreadyOpen"      );}//会话已打开	你已经建立了一个会话，又重复 OpenSession
    public static final int RSPCODE_TransactionCancelled    = 0x201F; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_TransactionCancelled      , "TransactionCancelled"    );}//事务已取消	对方（或网络超时）取消了本次传输
    public static final int RSPCODE_SpecificationOfDestinationUnsupported = 0x2020; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_SpecificationOfDestinationUnsupported, "");}//指定目标不支持	在复制/移动时，目标路径非法
    //Nikon 扩展响应码
    public static final int RSPCODE_Nikon_HardwareError         	= 0xA001; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_HardwareError               , "Nikon_HardwareError"            );}//硬件错误	相机内部硬件故障（如快门组件异常、传感器问题），操作无法继续。
    public static final int RSPCODE_Nikon_OutOfFocus	            = 0xA002; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_OutOfFocus                  , "Nikon_OutOfFocus"               );}//未合焦	在要求自动对焦（AF）或拍摄时，相机无法锁定焦点（例如光线太暗、目标太近）。
    public static final int RSPCODE_Nikon_ChangeCameraModeFailed	= 0xA003; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_ChangeCameraModeFailed      , "Nikon_ChangeCameraModeFailed"   );}//切换相机模式失败	尝试从当前模式（如拍照模式）切换到另一种模式（如视频模式）时被相机拒绝。
    public static final int RSPCODE_Nikon_InvalidStatus             = 0xA004; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_InvalidStatus               , "Nikon_InvalidStatus"            );}//无效状态	相机当前处于不适合执行该操作的状态（例如正在写卡、正在对焦）。
    public static final int RSPCODE_Nikon_SetPropertyNotSupported	= 0xA005; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_SetPropertyNotSupported     , "Nikon_SetPropertyNotSupported"  );}//设置属性不支持	尝试修改某个设备属性（如 ISO、白平衡）时，相机明确不支持该属性或该值。
    public static final int RSPCODE_Nikon_WbResetError              = 0xA006; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_WbResetError                , "Nikon_WbResetError"             );}//白平衡重置错误	重置白平衡到默认值时发生错误（可能预设值损坏）。
    public static final int RSPCODE_Nikon_DustReferenceError        = 0xA007; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_DustReferenceError          , "Nikon_DustReferenceError"       );}//灰尘参考数据错误	读取或设置灰尘清除参考数据时失败（用于相机除尘功能）。
    public static final int RSPCODE_Nikon_ShutterSpeedBulb          = 0xA008; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_ShutterSpeedBulb            , "Nikon_ShutterSpeedBulb"         );}//快门速度为 B 门	当前相机快门处于 B 门（长曝光）模式，无法执行某些需要精确曝光时间的操作（如连拍）。
    public static final int RSPCODE_Nikon_MirrorUpSequence          = 0xA009; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_MirrorUpSequence            , "Nikon_MirrorUpSequence"         );}//反光镜预升序列	相机正处在反光镜预升状态（用于减少震动），此时可能无法进行某些操作。
    public static final int RSPCODE_Nikon_CameraModeNotAdjustFNumber= 0xA00A; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_CameraModeNotAdjustFNumber  , "Nikon_CameraModeNotAdjustFNumber");}//相机模式不允许调整光圈	当前拍摄模式（如程序自动）下无法手动调整光圈值。
    public static final int RSPCODE_Nikon_NotLiveView               = 0xA00B; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_NotLiveView                 , "Nikon_NotLiveView"              );}//未处于实时取景模式	在未开启实时取景（Live View）的情况下，执行了需要实时画面的操作（如 GetLiveViewImage）。
    public static final int RSPCODE_Nikon_MfDriveStepEnd            = 0xA00C; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_MfDriveStepEnd              , "Nikon_MfDriveStepEnd"           );}//手动对焦驱动到达终点	手动对焦驱动（MfDrive）时，镜头已经达到对焦环的物理极限（最近或最远端）。
    public static final int RSPCODE_Nikon_MfDriveStepInsufficiency  = 0xA00E; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_MfDriveStepInsufficiency    , "Nikon_MfDriveStepInsufficiency" );}//手动对焦驱动步进不足	手动对焦驱动时，请求的步进量太小或无效，无法执行。
    public static final int RSPCODE_Nikon_AdvancedTransferCancel    = 0xA022; static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Nikon_AdvancedTransferCancel      , "Nikon_AdvancedTransferCancel"   );}//高级传输已取消	在高速分块下载（如 GetPartialObjectHiSpeed）过程中，传输被对方或用户取消。
    // Canon 扩展响应码
    public static final int RSPCODE_Canon_Not_Ready                 = 0xA102;static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Canon_Not_Ready                    , "Canon_Not_Ready"                );}//相机未就绪，设备正忙，无法响应你的指令
    public static final int RSPCODE_Canon_MemoryStatusNotReady      = 0xA106;static {RSPCODE_DESCRIPTIONS.put(RSPCODE_Canon_MemoryStatusNotReady         , "Canon_MemoryStatusNotReady"     );}//存储卡状态未就绪，相机无法访问存储卡来完成读写操作

    // ---------------------------------------------------------------------------------------------
    // Operation type definitions
    // 操作类型定义

    private static final PtpOperation[] PTP_OPERATIONS = {
            new PtpOperation(OPSCODE_GetDeviceInfo   , 0, 0, 0, DataFlow.DATA_IN, PtpDataType.DeviceInfoDataSet.class , new int[] {RSPCODE_OK, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_OpenSession     , 1, 1, 0                                                        , new int[] {RSPCODE_OK, RSPCODE_ParameterNotSupported, RSPCODE_InvalidParameter, RSPCODE_SessionAlreadyOpen, RSPCODE_DeviceBusy}),
            new PtpOperation(OPSCODE_CloseSession    , 0, 0, 0                                                        , new int[] {RSPCODE_OK, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_GetStorageIDs   , 0, 0, 0, DataFlow.DATA_IN, PtpDataType.StorageIdArray.class    , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_GetStorageInfo  , 1, 1, 0, DataFlow.DATA_IN, PtpDataType.StorageInfoDataSet.class, new int[] {RSPCODE_OK, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_AccessDenied, RSPCODE_InvalidStorageID, RSPCODE_StoreNotAvailable, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_GetNumObjects   , 1, 3, 1                                                        , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidStorageID, RSPCODE_StoreNotAvailable, RSPCODE_SpecificationByFormatUnsupported, RSPCODE_InvalidCodeFormat, RSPCODE_ParameterNotSupported, RSPCODE_InvalidParentObject, RSPCODE_InvalidObjectHandle, RSPCODE_InvalidParameter}),
            new PtpOperation(OPSCODE_GetObjectHandles, 1, 3, 0, DataFlow.DATA_IN, PtpDataType.ObjectHandleArray.class , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidStorageID, RSPCODE_StoreNotAvailable, RSPCODE_InvalidObjectFormatCode, RSPCODE_SpecificationByFormatUnsupported, RSPCODE_InvalidCodeFormat, RSPCODE_InvalidObjectHandle, RSPCODE_InvalidParameter, RSPCODE_ParameterNotSupported, RSPCODE_InvalidParentObject, RSPCODE_InvalidObjectHandle}),
            new PtpOperation(OPSCODE_GetObjectInfo   , 1, 1, 0, DataFlow.DATA_IN, PtpDataType.ObjectInfoDataSet.class , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidObjectHandle, RSPCODE_StoreNotAvailable, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_GetObject       , 1, 1, 0, DataFlow.DATA_IN, PtpDataType.Object.class            , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidObjectHandle, RSPCODE_InvalidParameter, RSPCODE_StoreNotAvailable, RSPCODE_ParameterNotSupported, RSPCODE_IncompleteTransfer}),
            new PtpOperation(OPSCODE_GetThumb        , 1, 1, 0, DataFlow.DATA_IN, PtpDataType.Object.class            , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidObjectHandle, RSPCODE_NoThumbnailPresent, RSPCODE_InvalidObjectFormatCode, RSPCODE_StoreNotAvailable, RSPCODE_ParameterNotSupported}),
            new PtpOperation(OPSCODE_InitiateCapture , 2, 2, 0                                                        , new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidStorageID, RSPCODE_StoreFull, RSPCODE_InvalidObjectFormatCode, RSPCODE_InvalidParameter, RSPCODE_StoreNotAvailable, RSPCODE_InvalidCodeFormat, RSPCODE_DeviceBusy, RSPCODE_ParameterNotSupported, RSPCODE_AccessDenied}),
            new PtpOperation(OPSCODE_Nikon_InitiateCaptureRecInMedia, 1, 2, 0, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidStorageID, RSPCODE_StoreFull, RSPCODE_InvalidObjectFormatCode, RSPCODE_InvalidParameter, RSPCODE_StoreNotAvailable, RSPCODE_InvalidCodeFormat, RSPCODE_DeviceBusy, RSPCODE_ParameterNotSupported, RSPCODE_AccessDenied, RSPCODE_Nikon_HardwareError, RSPCODE_Nikon_OutOfFocus, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_SetControlMode       , 1, 1, 0, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidParameter, RSPCODE_DeviceBusy, RSPCODE_AccessDenied, RSPCODE_Nikon_ChangeCameraModeFailed, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_DeviceReady           , 0, 0, 0, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_DeviceBusy, RSPCODE_AccessDenied, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_HostRegistrationPrepare, 0, 0, 0, DataFlow.DATA_IN, PtpDataType.Object.class, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_TransactionCancelled, RSPCODE_AccessDenied, RSPCODE_DeviceBusy, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_HostRegistrationConfirm, 1, 1, 0, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidParameter, RSPCODE_TransactionCancelled, RSPCODE_AccessDenied, RSPCODE_DeviceBusy, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_ChangeApplicationMode    , 1, 1, 0, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidParameter, RSPCODE_TransactionCancelled, RSPCODE_AccessDenied, RSPCODE_DeviceBusy, RSPCODE_Nikon_InvalidStatus}),
            new PtpOperation(OPSCODE_Nikon_GetPartialImage           , 4, 4, 2, DataFlow.DATA_IN, PtpDataType.Object.class, new int[] {RSPCODE_OK, RSPCODE_OperationNotSupported, RSPCODE_SessionNotOpen, RSPCODE_InvalidTransactionID, RSPCODE_InvalidObjectHandle, RSPCODE_InvalidParameter, RSPCODE_StoreNotAvailable, RSPCODE_AccessDenied, RSPCODE_DeviceBusy, RSPCODE_Nikon_InvalidStatus})
    };

    // ---------------------------------------------------------------------------------------------
    // Operation definition

    protected enum DataFlow {NONE, DATA_OUT, DATA_IN}

    protected PtpDataType.OperationCode mOperationCode;
    protected int mMinNumberRequestParameters;
    protected int mMaxNumberRequestParameters;
    protected int mNumberResponseParameters;
    protected DataFlow mDataFlow;
    protected Class mDataType;
    protected int[] mAllowedRspCodes;

    public class Request {
        protected long[] mParameters = new long[0];
        protected PtpDataType mData;

        public int getOperationCode() {return mOperationCode.mValue;}
        public long[] getParameters() {return mParameters;}
        public void setParameters(long[] parameters) {mParameters = parameters;}
        public boolean hasData() {return mDataFlow == DataFlow.DATA_OUT;}
        public PtpDataType getData() {return mData;}

        public void validate() throws PtpExceptions.PtpProtocolViolation {
            if ((mParameters == null) || (mParameters.length > mMaxNumberRequestParameters) || (mParameters.length < mMinNumberRequestParameters))
                throw new PtpExceptions.PtpProtocolViolation("Invalid number of request parameters given!");
            if ((mDataFlow != DataFlow.DATA_OUT) && (mData != null))
                throw new PtpExceptions.PtpProtocolViolation("Request has data but doesn't need any!");
            if ((mDataFlow == DataFlow.DATA_OUT) && (mData == null))
                throw new PtpExceptions.PtpProtocolViolation("Request requires data but doesn't has any!");
            if ((mDataFlow == DataFlow.DATA_OUT) && !mData.getClass().equals(mDataType))
                throw new PtpExceptions.PtpProtocolViolation("Request data is of wrong class type!");
        }

        public String toString() {return "[OpsReq][OpsCode: " + mOperationCode + ", Parameters: " + arrayToString(mParameters) + ", Data: " + mData + "]";}
    }

    public class Response {
        protected PtpDataType.ResponseCode mRspCode = new PtpDataType.ResponseCode(RSPCODE_Undefined);
        protected long[] mParameters = new long[0];
        protected PtpTransport.PayloadBuffer mDataBuffer;
        private PtpDataType mData;

        public boolean isSuccess() {return mRspCode.mValue == RSPCODE_OK;}
        public int getResponseCode() {return mRspCode.mValue;}
        public void setResponseCode(int responseCode) {mRspCode = new PtpDataType.ResponseCode(responseCode);}
        public long[] getParameters() {return mParameters;}
        public void setParameters(long[] parameters) {mParameters = parameters;}
        public PtpDataType getData() {return mData;}
        public void setData(PtpTransport.PayloadBuffer buffer) {mDataBuffer = buffer;}

        public void validate() throws PtpExceptions.PtpProtocolViolation {
            if (!intArrayContains(mAllowedRspCodes, mRspCode.mValue))
                throw new PtpExceptions.PtpProtocolViolation("Invalid response code (OpsCode: " + mOperationCode + ", Rspcode: " + mRspCode + ")");
            // 失败响应可能不返回响应参数，只对成功响应校验收到的参数个数
            if (isSuccess() && ((mParameters == null) || (mParameters.length != mNumberResponseParameters)))
                throw new PtpExceptions.PtpProtocolViolation("Invalid number of response parameters received!");
            if ((mDataFlow != DataFlow.DATA_IN) && (mDataBuffer != null))
                throw new PtpExceptions.PtpProtocolViolation("Received data, didn't expect any!");
            // 失败响应通常没有有效数据；只有成功响应才解析数据阶段
            if (mDataFlow == DataFlow.DATA_IN && mRspCode.mValue == RSPCODE_OK) {
                if (mDataBuffer == null) throw new PtpExceptions.PtpProtocolViolation("Expected data but didn't receive any!");
                try {mData = (PtpDataType) mDataType.newInstance();}
                catch (Exception e) {throw new PtpExceptions.PtpProtocolViolation("Error instantiating result data class!", e);}
                try {mData.read(mDataBuffer); mDataBuffer = null;}
                catch (Exception e) {throw new PtpExceptions.PtpProtocolViolation("Error parsing response data!", e);}
            }
            if (mData != null) LOG.info("PTP: Response data received: " + mData);
        }

        public String toString() {return "[OpsRsp][RpsCode: " + mRspCode + ", Parameters: " + arrayToString(mParameters) + ", Data: " + mData + "]";}
    }

    // ---------------------------------------------------------------------------------------------
    // Constructors

    private PtpOperation(int operationCode, int minNumberRequestParameters, int maxNumberRequestParameters, int numberResponseParameters, int[] allowedRspCodes) {
        this(operationCode, minNumberRequestParameters, maxNumberRequestParameters, numberResponseParameters, DataFlow.NONE, null, allowedRspCodes);
    }
    private PtpOperation(int operationCode, int minNumberRequestParameters, int maxNumberRequestParameters, int numberResponseParameters, DataFlow dataFlow, Class<? extends PtpDataType> dataType, int[] allowedRspCodes) {
        mOperationCode = new PtpDataType.OperationCode(operationCode);
        mMinNumberRequestParameters = minNumberRequestParameters;
        mMinNumberRequestParameters = maxNumberRequestParameters;
        mDataType = dataType;
        mDataFlow = dataFlow;
        mAllowedRspCodes = allowedRspCodes;
        mNumberResponseParameters = numberResponseParameters;
    }

    // ---------------------------------------------------------------------------------------------
    // Request/Response accessors

    private Request createRequest() {return new Request();}
    public static Request createRequest(int operationCode) {
        PtpOperation operation = getOperation(operationCode);
        return operation == null ? null : operation.createRequest();
    }

    private Response createRespone() {return new Response();}
    public static Response createResponse(Request request) {
        PtpOperation operation = getOperation(request.getOperationCode());
        return operation == null ? null : operation.createRespone();
    }

    // ---------------------------------------------------------------------------------------------
    // Helper functions

    private boolean intArrayContains(int[] intArray, int element) {
        for (int i : intArray) if (i == element) return true;
        return false;
    }

    private static PtpOperation getOperation(int operationCode) {
        PtpOperation operation = null;
        for (PtpOperation o : PTP_OPERATIONS)
            if (o.mOperationCode.mValue == operationCode) {operation = o; break;}
        if (operation == null) return null;
        return operation;
    }

    private static String arrayToString(long[] params) {
        String output = "{ ";
        for (long l : params) output += String.format("0x%08x, ", l);
        output += "}";
        return output;
    }
}
