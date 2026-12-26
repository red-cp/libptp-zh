package com.fimagena.libptp;

import java.util.HashMap;
import java.util.Map;
//标准 PTP 设备属性码
public class PtpDevicePropCode {

    public static final int PROP_UNDEFINED                  = 0x5000;
    public static final int PROP_BATTERY_LEVEL              = 0x5001;//电池电量
    public static final int PROP_FUNCTIONAL_MODE            = 0x5002;//
    public static final int PROP_IMAGE_SIZE                 = 0x5003;//图像尺寸
    public static final int PROP_COMPRESSION_SETTING        = 0x5004;//压缩设置
    public static final int PROP_WHITE_BALANCE              = 0x5005;//白平衡
    public static final int PROP_RGB_GAIN                   = 0x5006;//
    public static final int PROP_F_NUMBER                   = 0x5007;//光圈值（F数）
    public static final int PROP_FOCAL_LENGTH               = 0x5008;//焦距
    public static final int PROP_FOCUS_DISTANCE             = 0x5009;//
    public static final int PROP_FOCUS_MODE                 = 0x500A;//对焦模式
    public static final int PROP_EXPOSURE_METERING_MODE     = 0x500B;//测光模式
    public static final int PROP_FLASH_MODE                 = 0x500C;//闪光模式
    public static final int PROP_EXPOSURE_TIME              = 0x500D;//曝光时间
    public static final int PROP_EXPOSURE_PROGRAM_MODE      = 0x500E;//曝光程序模式
    public static final int PROP_EXPOSURE_INDEX             = 0x500F;//曝光指数（ISO感光度）
    public static final int PROP_EXPOSURE_BIAS_COMPENSATION = 0x5010;//曝光补偿
    public static final int PROP_DATE_TIME                  = 0x5011;//日期时间
    public static final int PROP_CAPTURE_DELAY              = 0x5012;//
    public static final int PROP_STILL_CAPTURE_MODE         = 0x5013;//静态拍摄模式
    public static final int PROP_CONTRAST                   = 0x5014;//
    public static final int PROP_SHARPNESS                  = 0x5015;//
    public static final int PROP_DIGITAL_ZOOM               = 0x5016;//
    public static final int PROP_EFFECT_MODE                = 0x5017;//
    public static final int PROP_BURST_NUMBER               = 0x5018;//连拍张数
    public static final int PROP_BURST_INTERVAL             = 0x5019;//
    public static final int PROP_TIMELAPSE_NUMBER           = 0x501A;//
    public static final int PROP_TIMELAPSE_INTERVAL         = 0x501B;//
    public static final int PROP_FOCUS_METERING_MODE        = 0x501C;//
    public static final int PROP_UPLOAD_URL                 = 0x501D;//
    public static final int PROP_ARTIST                     = 0x501E;//作者/艺术家
    public static final int PROP_COPYRIGHT_INFO             = 0x501F;//版权信息

    // ======================== 厂商扩展码 (示例) ========================
    public static final int PROP_VENDOR_EXT_D303            = 0xD303; // Unknown DPC code[reference:4]
    public static final int PROP_VENDOR_EXT_D406            = 0xD406; // Session Initiator Info[reference:6] 会话发起者信息
    public static final int PROP_VENDOR_EXT_D407            = 0xD407; // Perceived Device Type[reference:8] 感知设备类型

    // ======================== 描述映射 ========================
    public static final Map<Integer, String> PROPCODE_DESCRIPTIONS = new HashMap<>();

    static {
        // 标准属性
        PROPCODE_DESCRIPTIONS.put(PROP_UNDEFINED, "Undefined");
        PROPCODE_DESCRIPTIONS.put(PROP_BATTERY_LEVEL, "Battery Level");
        PROPCODE_DESCRIPTIONS.put(PROP_FUNCTIONAL_MODE, "Functional Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_IMAGE_SIZE, "Image Size");
        PROPCODE_DESCRIPTIONS.put(PROP_COMPRESSION_SETTING, "Compression Setting");
        PROPCODE_DESCRIPTIONS.put(PROP_WHITE_BALANCE, "White Balance");
        PROPCODE_DESCRIPTIONS.put(PROP_RGB_GAIN, "RGB Gain");
        PROPCODE_DESCRIPTIONS.put(PROP_F_NUMBER, "F-Number");
        PROPCODE_DESCRIPTIONS.put(PROP_FOCAL_LENGTH, "Focal Length");
        PROPCODE_DESCRIPTIONS.put(PROP_FOCUS_DISTANCE, "Focus Distance");
        PROPCODE_DESCRIPTIONS.put(PROP_FOCUS_MODE, "Focus Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_EXPOSURE_METERING_MODE, "Exposure Metering Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_FLASH_MODE, "Flash Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_EXPOSURE_TIME, "Exposure Time");
        PROPCODE_DESCRIPTIONS.put(PROP_EXPOSURE_PROGRAM_MODE, "Exposure Program Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_EXPOSURE_INDEX, "Exposure Index");
        PROPCODE_DESCRIPTIONS.put(PROP_EXPOSURE_BIAS_COMPENSATION, "Exposure Bias Compensation");
        PROPCODE_DESCRIPTIONS.put(PROP_DATE_TIME, "Date Time");
        PROPCODE_DESCRIPTIONS.put(PROP_CAPTURE_DELAY, "Capture Delay");
        PROPCODE_DESCRIPTIONS.put(PROP_STILL_CAPTURE_MODE, "Still Capture Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_CONTRAST, "Contrast");
        PROPCODE_DESCRIPTIONS.put(PROP_SHARPNESS, "Sharpness");
        PROPCODE_DESCRIPTIONS.put(PROP_DIGITAL_ZOOM, "Digital Zoom");
        PROPCODE_DESCRIPTIONS.put(PROP_EFFECT_MODE, "Effect Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_BURST_NUMBER, "Burst Number");
        PROPCODE_DESCRIPTIONS.put(PROP_BURST_INTERVAL, "Burst Interval");
        PROPCODE_DESCRIPTIONS.put(PROP_TIMELAPSE_NUMBER, "Timelapse Number");
        PROPCODE_DESCRIPTIONS.put(PROP_TIMELAPSE_INTERVAL, "Timelapse Interval");
        PROPCODE_DESCRIPTIONS.put(PROP_FOCUS_METERING_MODE, "Focus Metering Mode");
        PROPCODE_DESCRIPTIONS.put(PROP_UPLOAD_URL, "Upload URL");
        PROPCODE_DESCRIPTIONS.put(PROP_ARTIST, "Artist");
        PROPCODE_DESCRIPTIONS.put(PROP_COPYRIGHT_INFO, "Copyright Info");

        // 厂商扩展
        PROPCODE_DESCRIPTIONS.put(PROP_VENDOR_EXT_D303, "Unknown DPC Code (Vendor Ext)");
        PROPCODE_DESCRIPTIONS.put(PROP_VENDOR_EXT_D406, "Session Initiator Info (Vendor Ext)");
        PROPCODE_DESCRIPTIONS.put(PROP_VENDOR_EXT_D407, "Perceived Device Type (Vendor Ext)");
    }
}
