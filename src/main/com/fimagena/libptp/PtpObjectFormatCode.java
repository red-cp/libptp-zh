package com.fimagena.libptp;

import java.util.HashMap;
import java.util.Map;

//标准 PTP 格式码常量
public class PtpObjectFormatCode {
    // 基础文件类型（0x3000 - 0x300F）
    public static final int FORMAT_UNDEFINED          = 0x3000; // 未定义
    public static final int FORMAT_ASSOCIATION        = 0x3001; // 目录/相册
    public static final int FORMAT_SCRIPT             = 0x3002; // 脚本
    public static final int FORMAT_EXECUTABLE         = 0x3003; // 可执行文件
    public static final int FORMAT_TEXT               = 0x3004; // 文本
    public static final int FORMAT_HTML               = 0x3005; // HTML
    public static final int FORMAT_DPOF               = 0x3006; // DPOF 文件
    public static final int FORMAT_AIFF               = 0x3007; // AIFF 音频
    public static final int FORMAT_WAV                = 0x3008; // WAV 音频
    public static final int FORMAT_MP3                = 0x3009; // MP3 音频
    public static final int FORMAT_AVI                = 0x300A; // AVI 视频
    public static final int FORMAT_MPEG               = 0x300B; // MPEG 视频
    public static final int FORMAT_ASF                = 0x300C; // ASF 视频
    public static final int FORMAT_QT                 = 0x300D; // QuickTime 视频

    // 图像格式（0x3800 - 0x38FF）
    public static final int FORMAT_JPEG               = 0x3801; // JPEG 图像
    public static final int FORMAT_TIFF               = 0x3802; // TIFF 图像
    public static final int FORMAT_TIFF_IT            = 0x3803; // TIFF/IT
    public static final int FORMAT_GIF                = 0x3804; // GIF
    public static final int FORMAT_JPEG2000           = 0x3805; // JPEG2000
    public static final int FORMAT_BMP                = 0x3806; // BMP
    public static final int FORMAT_PNG                = 0x3807; // PNG
    public static final int FORMAT_JPEGXR             = 0x3808; // JPEG XR
    public static final int FORMAT_RAW                = 0x3809; // 通用 RAW

    // 各种 RAW 格式（0x3810 - 0x3820）
    public static final int FORMAT_RAW_CIFF           = 0x3810; // CIFF RAW
    public static final int FORMAT_RAW_IIQ            = 0x3811; // IIQ RAW
    public static final int FORMAT_RAW_RAF            = 0x3812; // RAF RAW
    public static final int FORMAT_RAW_CR2            = 0x3813; // CR2 RAW
    public static final int FORMAT_RAW_CRW            = 0x3814; // CRW RAW
    public static final int FORMAT_RAW_MRW            = 0x3815; // MRW RAW
    public static final int FORMAT_RAW_NEF            = 0x3816; // NEF RAW (尼康)
    public static final int FORMAT_RAW_ORF            = 0x3817; // ORF RAW (奥林巴斯)
    public static final int FORMAT_RAW_SR2            = 0x3818; // SR2 RAW (索尼)
    public static final int FORMAT_RAW_DNG            = 0x3819; // DNG RAW
    public static final int FORMAT_RAW_3FR            = 0x381A; // 3FR RAW
    public static final int FORMAT_RAW_ARW            = 0x381B; // ARW RAW (索尼)
    public static final int FORMAT_RAW_RWL            = 0x381C; // RWL RAW
    public static final int FORMAT_RAW_RW2            = 0x381D; // RW2 RAW (松下)
    public static final int FORMAT_RAW_RWZ            = 0x381E; // RWZ RAW

    // 厂商特定示例（尼康）
    public static final int FORMAT_NIKON_NEF_VENDOR   = 0xB101;   // 尼康 NEF 的厂商码（有的设备使用）
    public static final int FORMAT_NIKON_B200         = 0xB200;   // 尼康特定，可能是NEF (尼康电子格式)
    public static final int FORMAT_NIKON_B982         = 0xB982;   // 尼康特定，可能是MOV

    // ======================== 描述映射 ========================
    public static final Map<Integer, String> FORMAT_DESCRIPTIONS = new HashMap<>();

    static {
        // 基础类型
        FORMAT_DESCRIPTIONS.put(FORMAT_UNDEFINED,    "Undefined");
        FORMAT_DESCRIPTIONS.put(FORMAT_ASSOCIATION,  "Association / Directory");
        FORMAT_DESCRIPTIONS.put(FORMAT_SCRIPT,       "Script");
        FORMAT_DESCRIPTIONS.put(FORMAT_EXECUTABLE,   "Executable");
        FORMAT_DESCRIPTIONS.put(FORMAT_TEXT,         "Text");
        FORMAT_DESCRIPTIONS.put(FORMAT_HTML,         "HTML");
        FORMAT_DESCRIPTIONS.put(FORMAT_DPOF,         "DPOF");
        FORMAT_DESCRIPTIONS.put(FORMAT_AIFF,         "AIFF Audio");
        FORMAT_DESCRIPTIONS.put(FORMAT_WAV,          "WAV Audio");
        FORMAT_DESCRIPTIONS.put(FORMAT_MP3,          "MP3 Audio");
        FORMAT_DESCRIPTIONS.put(FORMAT_AVI,          "AVI Video");
        FORMAT_DESCRIPTIONS.put(FORMAT_MPEG,         "MPEG Video");
        FORMAT_DESCRIPTIONS.put(FORMAT_ASF,          "ASF Video");
        FORMAT_DESCRIPTIONS.put(FORMAT_QT,           "QuickTime Video");

        // 图像
        FORMAT_DESCRIPTIONS.put(FORMAT_JPEG,         "JPEG Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_TIFF,         "TIFF Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_TIFF_IT,      "TIFF/IT Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_GIF,          "GIF Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_JPEG2000,     "JPEG2000 Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_BMP,          "BMP Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_PNG,          "PNG Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_JPEGXR,       "JPEG XR Image");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW,          "Generic RAW");

        // RAW 子类型
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_CIFF,     "CIFF RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_IIQ,      "IIQ RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_RAF,      "RAF RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_CR2,      "CR2 RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_CRW,      "CRW RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_MRW,      "MRW RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_NEF,      "NEF RAW (Nikon)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_ORF,      "ORF RAW (Olympus)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_SR2,      "SR2 RAW (Sony)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_DNG,      "DNG RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_3FR,      "3FR RAW (Hasselblad)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_ARW,      "ARW RAW (Sony)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_RWL,      "RWL RAW");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_RW2,      "RW2 RAW (Panasonic)");
        FORMAT_DESCRIPTIONS.put(FORMAT_RAW_RWZ,      "RWZ RAW");

        // 厂商特定（尼康）
        FORMAT_DESCRIPTIONS.put(FORMAT_NIKON_NEF_VENDOR, "NEF RAW (Nikon Vendor)");
        FORMAT_DESCRIPTIONS.put(FORMAT_NIKON_B200,       "Nikon Vendor Ext (0xB200)-NEF");
        FORMAT_DESCRIPTIONS.put(FORMAT_NIKON_B982,       "Nikon Vendor Ext (0xB982)-MOV");
        // 可根据需要继续添加其他厂商码
    }
}
