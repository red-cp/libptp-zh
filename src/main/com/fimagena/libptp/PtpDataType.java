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

import java.io.Serializable;
import java.lang.reflect.Array;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 定义PTP数据类型（UINT16、字符串、数组、设备信息数据集等），支持序列化/反序列化
 */
    public abstract class PtpDataType {

    protected abstract void write(PtpTransport.PayloadBuffer out);

    protected abstract void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType;

    @Override
    public String toString() {
        return "";
    }

    public void writeToBuffer(PtpTransport.PayloadBuffer out) {
        write(out);
    }


    // ---------------------------------------------------------------------------------------------
    // Primitive Datatypes


    public static class UInt16 extends PtpDataType implements Serializable {
        public int mValue;

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            out.writeUInt16(mValue);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError {
            mValue = in.readUInt16();
        }

        @Override
        public String toString() {
            return String.format("0x%04x", mValue);
        }

        public UInt16() {
        }

        public UInt16(int value) {
            mValue = value;
        }
    }

    public static class UInt32 extends PtpDataType implements Serializable {
        public long mValue;

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            out.writeUInt32(mValue);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError {
            mValue = in.readUInt32();
        }

        @Override
        public String toString() {
            return String.format("0x%08x", mValue);
        }

        public UInt32() {
        }

        public UInt32(long value) {
            mValue = value;
        }
    }

    public static class UInt64 extends PtpDataType implements Serializable {
        public long mValue;

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            out.writeUInt64(mValue);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError {
            mValue = in.readUInt64();
        }

        @Override
        public String toString() {
            return String.format("0x%016x", mValue);
        }

        public UInt64() {
        }

        public UInt64(long value) {
            mValue = value;
        }
    }

    public static class Datacode extends UInt16 implements Serializable {
    }

    public static class PtpString extends PtpDataType implements Serializable {
        public String mString = "";

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            if (mString.length() == 0) {
                out.writeUInt8((short) 0);
                return;
            }

            out.writeUInt8((short) (mString.length() + 1));
            for (int i = 0; i < mString.length(); i++)
                out.writeUInt16((short) mString.charAt(i));
            out.writeUInt16(0);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            int length = in.readUInt8();
            if (length == 0) {
                mString = "";
                return;
            }

            char[] stringBuffer = new char[length - 1];
            for (int i = 0; i < (length - 1); i++) {
                stringBuffer[i] = (char) in.readUInt16();
                if (stringBuffer[i] == 0)
                    throw new PtpExceptions.MalformedDataType("PtpString null-terminated before stated length!");
            }
            if (in.readUInt16() != 0)
                throw new PtpExceptions.MalformedDataType("PtpString not null-terminated at stated length!");
            mString = new String(stringBuffer, 0, length - 1);
        }

        @Override
        public String toString() {
            return "\"" + mString + "\"";
        }

        public PtpString() {
        }

        public PtpString(String s) {
            if (s.length() > 254) s = s.substring(0, 254);
            mString = s;
        }
    }


    public static class ArrayType<DT extends PtpDataType> extends PtpDataType implements Serializable {
        protected DT[] mArrayData;

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            out.writeUInt32(mArrayData.length);
            for (DT dt : mArrayData) dt.write(out);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            long arrayLength = in.readUInt32();
            Class dtClass = mArrayData.getClass().getComponentType();
            // TODO...: potentially dangerous, can lead to OOM
            mArrayData = (DT[]) Array.newInstance(dtClass, (int) arrayLength);

            for (int i = 0; i < arrayLength; i++) {
                try {
                    mArrayData[i] = (DT) dtClass.newInstance();
                } catch (InstantiationException | IllegalAccessException e) {
                }
                mArrayData[i].read(in);
            }
        }

        @Override
        public String toString() {
            String output = "{ ";
            for (DT dt : mArrayData) output += dt.toString() + ", ";
            output += "}";
            return output;
        }

        public ArrayType(Class dtClass) {
            mArrayData = (DT[]) Array.newInstance(dtClass, 0);
        }
    }


    // ---------------------------------------------------------------------------------------------
    // Derived Datatypes


    public static class OperationCode extends Datacode implements Serializable {
        public String toString() {
            return super.toString() + " (" + PtpOperation.OPSCODE_DESCRIPTIONS.get(mValue) + ")";
        }

        public OperationCode(int value) {
            mValue = value;
        }

        public OperationCode() {
        }
    }

    public static class ResponseCode extends Datacode implements Serializable {
        public String toString() {
            return super.toString() + " (" + PtpOperation.RSPCODE_DESCRIPTIONS.get(mValue) + ")";
        }

        public ResponseCode(int value) {
            mValue = value;
        }

        public ResponseCode() {
        }
    }

    public static class EventCode extends Datacode implements Serializable {
        public String toString() {
            return super.toString() + " (" + PtpEvent.EVENTCODE_DESCRIPTIONS.get(mValue) + ")";
        }

        public EventCode(int value) {
            mValue = value;
        }

        public EventCode() {
        }
    }

    public static class DevicePropCode extends Datacode implements Serializable {
        @Override
        public String toString() {
            return super.toString() + " (" + PtpDevicePropCode.PROPCODE_DESCRIPTIONS.get(mValue) + ")";
        }

        public DevicePropCode() {
        }

        public DevicePropCode(int value) {
            mValue = value;
        }
    }

    /*public static class ObjectFormatCode extends Datacode implements Serializable {
        //未知，目录，非图像（其他文件），图像，原始
        public enum ObjectType {UNKNOWN, ASSOCIATION, NON_IMAGE, IMAGE, RAW}

        // TODO...: we should probably properly list the association-codes somewhere...?
        public ObjectType getType() {
            switch (mValue) {
                case 0xb101:
                    return ObjectType.RAW;
                case 0x3001:
                    return ObjectType.ASSOCIATION;
            }
            if ((mValue >= 0x3000) && (mValue <= 0x300c)) return ObjectType.NON_IMAGE;
            if ((mValue & 0x0800) != 0) return ObjectType.IMAGE;
            return ObjectType.UNKNOWN;
        }

        public ObjectFormatCode() {
        }

        public ObjectFormatCode(int value) {
            mValue = value;
        }
    }*/
    public static class ObjectFormatCode extends Datacode implements Serializable {
        public String toString() {
            return super.toString() + " (" + PtpObjectFormatCode.FORMAT_DESCRIPTIONS.get(mValue) + ")";
        }

        public ObjectFormatCode() {
        }

        public ObjectFormatCode(int value) {
            mValue = value;
        }
    }

    public static class StorageID extends UInt32 implements Serializable {
        public StorageID(long value) {
            mValue = value;
        }

        public StorageID() {
        }
    }

    public static class ObjectHandle extends UInt32 implements Serializable {
        public ObjectHandle(long value) {
            mValue = value;
        }

        public ObjectHandle() {
        }
    }

    public static class AssociationCode extends UInt16 implements Serializable {
        public AssociationCode(int value) {
            mValue = value;
        }

        public AssociationCode() {
        }
    }

    public static class AssociationDesc extends UInt32 implements Serializable {
        public AssociationDesc(int value) {
            mValue = value;
        }

        public AssociationDesc() {
        }
    }

    public static class PtpDateTime extends PtpString implements Serializable {
        public Date mDate = new Date();

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            mString = mDate != null ? new SimpleDateFormat("yyyyMMdd'T'HHmmssZ").format(mDate) : "";
            super.write(out);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            super.read(in);
            if ("".equals(mString)) {
                mDate = null;
                return;
            }
            mDate = new SimpleDateFormat("yyyyMMdd'T'HHmmss.SZ").parse(mString, new ParsePosition(0));
            if (mDate == null) mDate = new SimpleDateFormat("yyyyMMdd'T'HHmmssZ").parse(mString, new ParsePosition(0));
            if (mDate == null) mDate = new SimpleDateFormat("yyyyMMdd'T'HHmmss.S").parse(mString, new ParsePosition(0));
            if (mDate == null) mDate = new SimpleDateFormat("yyyyMMdd'T'HHmmss").parse(mString, new ParsePosition(0));
            if (mDate == null)
                throw new PtpExceptions.MalformedDataType("Cannot parse Date string (\"" + mString + "\")");
        }

        @Override
        public String toString() {
            return "[" + mDate + "]";
        }
    }

    public static class StorageIdArray extends ArrayType<StorageID> implements Serializable {
        public StorageIdArray() {
            super(StorageID.class);
        }
    }

    public static class ObjectHandleArray extends ArrayType<ObjectHandle> implements Serializable {
        public ObjectHandleArray() {
            super(ObjectHandle.class);
        }
    }

    /**
     * PTP 设备信息数据集（DeviceInfoDataSet），由 GetDeviceInfo 操作返回。
     * 包含了设备的基本能力、支持的指令、事件、属性以及格式列表。
     */
    public static class DeviceInfoDataSet extends PtpDataType implements Serializable {
        /**
         * PTP 标准版本号，通常为 0x0064（表示 PTP 1.0）。
         */
        public UInt16 mStandardVersion = new UInt16();
        /**
         * 厂商扩展 ID，0xFFFFFFFF 表示无扩展，否则为厂商分配的 GUID。
         */
        public UInt32 mVendorExtensionId = new UInt32();
        /**
         * 厂商扩展版本号，格式为 16 位版本号（如 0x006e）。
         */
        public UInt16 mVendorExtensionVersion = new UInt16();
        /**
         * 厂商扩展描述字符串，说明扩展的用途（例如 "Microsoft.com/DeviceServices: 1.0"）。
         */
        public PtpString mVendorExtensionDesc = new PtpString();
        /**
         * 功能模式，0x0000 表示标准模式，其他值可能表示厂商特定模式。
         */
        public UInt16 mFunctionalMode = new UInt16();
        /**
         * 支持的操作码列表（OperationCode），包含标准操作和厂商自定义操作。
         * 标准操作码定义在 PtpOperation 中，厂商自定义通常以 0x9xxx 开头。
         */
        public ArrayType<OperationCode> mOperationsSupported = new ArrayType<>(OperationCode.class);
        /**
         * 支持的事件码列表（EventCode），包含标准事件和厂商自定义事件。
         * 标准事件码定义在 PtpEvent 中，厂商自定义通常以 0xCxxx 开头。
         */
        public ArrayType<EventCode> mEventsSupported = new ArrayType<>(EventCode.class);
        /**
         * 支持的设备属性码列表（DevicePropCode），用于 Get/SetDevicePropValue 等操作。
         * 标准属性码定义参见 PTP 规范，厂商自定义以 0xDxxx 开头。
         */
        public ArrayType<DevicePropCode> mDevicePropertiesSupported = new ArrayType<>(DevicePropCode.class);
        /**
         * 设备支持的对象捕获格式（Capture Formats），即拍照时能生成的媒体格式。
         * 格式码（ObjectFormatCode）定义在 PTP 规范中，例如 0x3801 表示 JPEG。
         */
        public ArrayType<ObjectFormatCode> mCaptureFormats = new ArrayType<>(ObjectFormatCode.class);
        /**
         * 设备支持的图像格式（Image Formats），即设备能显示或处理的静态图像格式。
         * 包含捕获格式以及可能支持的其他格式（如 RAW、TIFF 等）。
         */
        public ArrayType<ObjectFormatCode> mImageFormats = new ArrayType<>(ObjectFormatCode.class);
        /**
         * 制造商名称（例如 "Nikon Corporation"）。
         */
        public PtpString mManufacturer = new PtpString();
        /**
         * 设备型号（例如 "Z50_2"）。
         */
        public PtpString mModel = new PtpString();
        /**
         * 设备固件版本（例如 "V1.03"）。
         */
        public PtpString mDeviceVersion = new PtpString();
        /**
         * 设备序列号（字符串形式）。
         */
        public PtpString mSerialNumber = new PtpString();

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            mStandardVersion.write(out);
            mVendorExtensionId.write(out);
            mVendorExtensionVersion.write(out);
            mVendorExtensionDesc.write(out);
            mFunctionalMode.write(out);
            mOperationsSupported.write(out);
            mEventsSupported.write(out);
            mDevicePropertiesSupported.write(out);
            mCaptureFormats.write(out);
            mImageFormats.write(out);
            mManufacturer.write(out);
            mModel.write(out);
            mDeviceVersion.write(out);
            mSerialNumber.write(out);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            mStandardVersion.read(in);
            mVendorExtensionId.read(in);
            mVendorExtensionVersion.read(in);
            mVendorExtensionDesc.read(in);
            mFunctionalMode.read(in);
            mOperationsSupported.read(in);
            mEventsSupported.read(in);
            mDevicePropertiesSupported.read(in);
            mCaptureFormats.read(in);
            mImageFormats.read(in);
            mManufacturer.read(in);
            mModel.read(in);
            mDeviceVersion.read(in);
            mSerialNumber.read(in);
        }

        @Override
        public String toString() {
            return "\n[DeviceInfoDataSet" + "]\n" +
                    "    [StandardVersion/PTP 标准版本号: " + mStandardVersion + "]\n" +
                    "    [VendorExtensionId/厂商扩展 ID: " + mVendorExtensionId + "]\n" +
                    "    [VendorExtensionVersion/厂商扩展版本号: " + mVendorExtensionVersion + "]\n" +
                    "    [VendorExtensionDesc/厂商扩展描述字符串: " + mVendorExtensionDesc + "]\n" +
                    "    [FunctionalMode/功能模式: " + mFunctionalMode + "]\n" +
                    "    [OperationsSupported/支持的操作码列表: " + mOperationsSupported + "]\n" +
                    "    [EventsSupported/支持的事件码列表: " + mEventsSupported + "]\n" +
                    "    [DevicePropertiesSupported/支持的设备属性码列表: " + mDevicePropertiesSupported + "]\n" +
                    "    [CaptureFormats/设备支持的对象捕获格式: " + mCaptureFormats + "]\n" +
                    "    [ImageFormats/设备支持的图像格式: " + mImageFormats + "]\n" +
                    "    [Manufacturer/制造商名称: " + mManufacturer + "]\n" +
                    "    [Model/设备型号: " + mModel + "]\n" +
                    "    [DeviceVersion/设备固件版本: " + mDeviceVersion + "]\n" +
                    "    [SerialNumber/设备序列号: " + mSerialNumber + "]\n";
        }
    }

    /**
     * PTP 存储信息数据集（StorageInfoDataSet），由 GetStorageInfo 操作返回。
     * 描述了设备上一个存储介质（如 SD 卡、内置存储）的详细属性。
     */
    public static class StorageInfoDataSet extends PtpDataType implements Serializable {
        /**
         * 存储介质类型（StorageType）。
         * 常见取值：
         * <ul>
         *   <li>0x0001：固定 ROM（内置存储）</li>
         *   <li>0x0002：可移除存储（如 SD 卡）</li>
         *   <li>0x0003：远程存储（网络驱动）</li>
         *   <li>0x0004：未定义或未知类型（本例中为 0x0004）</li>
         * </ul>
         */
        public UInt16 mStorageType = new UInt16();
        /**
         * 文件系统类型（FileSystemType）。
         * 常见取值：
         * <ul>
         *   <li>0x0000：未格式化</li>
         *   <li>0x0001：FAT12/16</li>
         *   <li>0x0002：FAT32</li>
         *   <li>0x0003：exFAT（本例中为 0x0003）</li>
         *   <li>0x0004：NTFS</li>
         *   <li>0x0005：其他</li>
         * </ul>
         */
        public UInt16 mFileSystemType = new UInt16();
        /**
         * 存储访问能力（AccessCapability）。
         * 表示对存储的读写权限：
         * <ul>
         *   <li>0x0000：只读（不可写）</li>
         *   <li>0x0001：可读写（普通模式）</li>
         *   <li>0x0002：支持按对象格式进行读写（本例中为 0x0002）</li>
         *   <li>0x0003：只读且支持对象格式限制</li>
         * </ul>
         */
        public UInt16 mAccessCapability = new UInt16();
        /**
         * 存储最大容量（字节数），以 64 位无符号整数表示。
         * 例如 0x0000001d40a00000 ≈ 125.9 GB（计算示例）。
         */
        public UInt64 mMaxCapacity = new UInt64();
        /**
         * 存储剩余可用空间（字节数），以 64 位无符号整数表示。
         * 例如 0x00000018d0300000 ≈ 106.8 GB。
         */
        public UInt64 mFreeSpaceInBytes = new UInt64();
        /**
         * 剩余可存储的图片数量（取决于设备估算），以 32 位无符号整数表示。
         * 并非总是精确，仅作为估算参考。
         */
        public UInt32 mFreeSpaceInImages = new UInt32();
        /**
         * 存储描述字符串（例如 "Internal Storage" 或空字符串）。
         */
        public PtpString mStorageDescription = new PtpString();
        /**
         * 卷标名称（用户可设置的存储标签），例如 "[Slot 1]"。
         */
        public PtpString mVolumeLabel = new PtpString();

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            mStorageType.write(out);
            mFileSystemType.write(out);
            mAccessCapability.write(out);
            mMaxCapacity.write(out);
            mFreeSpaceInBytes.write(out);
            mFreeSpaceInImages.write(out);
            mStorageDescription.write(out);
            mVolumeLabel.write(out);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            mStorageType.read(in);
            mFileSystemType.read(in);
            mAccessCapability.read(in);
            mMaxCapacity.read(in);
            mFreeSpaceInBytes.read(in);
            mFreeSpaceInImages.read(in);
            mStorageDescription.read(in);
            mVolumeLabel.read(in);
        }

        @Override
        public String toString() {
            return "\n[StorageInfoDataSet" + "]\n" +
                    "    [StorageType/存储介质类型: " + mStorageType + "]\n" +
                    "    [FileSystemType/文件系统类型: " + mFileSystemType + "]\n" +
                    "    [AccessCapability/存储访问能力: " + mAccessCapability + "]\n" +
                    "    [MaxCapacity/存储最大容量: " + mMaxCapacity + "]\n" +
                    "    [FreeSpaceInBytes/存储剩余可用空间: " + mFreeSpaceInBytes + "]\n" +
                    "    [FreeSpaceInImages/剩余可存储的图片数量: " + mFreeSpaceInImages + "]\n" +
                    "    [StorageDescription/存储描述字符串: " + mStorageDescription + "]\n" +
                    "    [VolumeLabel/卷标名称: " + mVolumeLabel + "]\n";
        }
    }


    /**
     * PTP 对象信息数据集（ObjectInfoDataSet），由 GetObjectInfo 操作返回。
     * 描述了设备中某个对象（照片、视频、文件夹等）的详细元数据。
     */
    public static class ObjectInfoDataSet extends PtpDataType implements Serializable {
        public StorageID mStorageID = new StorageID();
        public ObjectFormatCode mObjectFormatCode = new ObjectFormatCode();
        public UInt16 mProtectionStatus = new UInt16();
        public UInt32 mObjectCompressedSize = new UInt32();
        public ObjectFormatCode mThumbFormat = new ObjectFormatCode();
        public UInt32 mThumbCompressedSize = new UInt32();
        public UInt32 mThumbPixWidth = new UInt32();
        public UInt32 mThumbPixHeight = new UInt32();
        public UInt32 mImagePixWidth = new UInt32();
        public UInt32 mImagePixHeight = new UInt32();
        public UInt32 mImageBitDepth = new UInt32();
        public ObjectHandle mParentObject = new ObjectHandle();
        public AssociationCode mAssociationType = new AssociationCode();
        public AssociationDesc mAssociationDesc = new AssociationDesc();
        public UInt32 mSequenceNumber = new UInt32();
        public PtpString mFilename = new PtpString();
        public PtpDateTime mCaptureDate = new PtpDateTime();
        public PtpDateTime mModificationDate = new PtpDateTime();
        public PtpString mKeywords = new PtpString();

        @Override
        protected void write(PtpTransport.PayloadBuffer out) {
            mStorageID.write(out);
            mObjectFormatCode.write(out);
            mProtectionStatus.write(out);
            mObjectCompressedSize.write(out);
            mThumbFormat.write(out);
            mThumbCompressedSize.write(out);
            mThumbPixWidth.write(out);
            mThumbPixHeight.write(out);
            mImagePixWidth.write(out);
            mImagePixHeight.write(out);
            mImageBitDepth.write(out);
            mParentObject.write(out);
            mAssociationType.write(out);
            mAssociationDesc.write(out);
            mSequenceNumber.write(out);
            mFilename.write(out);
            mCaptureDate.write(out);
            mModificationDate.write(out);
            mKeywords.write(out);
        }

        @Override
        protected void read(PtpTransport.PayloadBuffer in) throws PtpTransport.TransportDataError, PtpExceptions.MalformedDataType {
            mStorageID.read(in);
            mObjectFormatCode.read(in);
            mProtectionStatus.read(in);
            mObjectCompressedSize.read(in);
            mThumbFormat.read(in);
            mThumbCompressedSize.read(in);
            mThumbPixWidth.read(in);
            mThumbPixHeight.read(in);
            mImagePixWidth.read(in);
            mImagePixHeight.read(in);
            mImageBitDepth.read(in);
            mParentObject.read(in);
            mAssociationType.read(in);
            mAssociationDesc.read(in);
            mSequenceNumber.read(in);
            mFilename.read(in);
            mCaptureDate.read(in);
            mModificationDate.read(in);
            mKeywords.read(in);
        }

        /**
         * 返回对象信息数据集的可读字符串，用于日志和调试输出。
         * 包含存储 ID、对象格式、保护状态、文件大小、缩略图与原图尺寸、父对象、
         * 关联类型、序号、文件名、拍摄/修改时间及关键字等元数据。
         */
        @Override
        public String toString() {
            return "\n[ObjectInfoDataSet" + "]\n" +
                    "    [StorageID/存储 ID: " + mStorageID + "]\n" +
                    "    [ObjectFormatCode/对象格式码: " + mObjectFormatCode + "]\n" +
                    "    [ProtectionStatus/保护状态: " + mProtectionStatus + "]\n" +
                    "    [ObjectCompressedSize/对象压缩大小: " + mObjectCompressedSize + "]\n" +
                    "    [ThumbFormat/缩略图格式: " + mThumbFormat + "]\n" +
                    "    [ThumbCompressedSize/缩略图压缩大小: " + mThumbCompressedSize + "]\n" +
                    "    [ThumbPixWidth/缩略图宽度: " + mThumbPixWidth + "]\n" +
                    "    [ThumbPixHeight/缩略图高度: " + mThumbPixHeight + "]\n" +
                    "    [ImagePixWidth/图像宽度: " + mImagePixWidth + "]\n" +
                    "    [ImagePixHeight/图像高度: " + mImagePixHeight + "]\n" +
                    "    [ImageBitDepth/图像位深: " + mImageBitDepth + "]\n" +
                    "    [ParentObject/父对象句柄: " + mParentObject + "]\n" +
                    "    [AssociationType/关联类型: " + mAssociationType + "]\n" +
                    "    [AssociationDesc/关联描述: " + mAssociationDesc + "]\n" +
                    "    [SequenceNumber/序列号: " + mSequenceNumber + "]\n" +
                    "    [Filename/文件名: " + mFilename + "]\n" +
                    "    [CaptureDate/拍摄时间: " + mCaptureDate + "]\n" +
                    "    [ModificationDate/修改时间: " + mModificationDate + "]\n" +
                    "    [Keywords/关键字: " + mKeywords + "]\n";
        }
    }


    public abstract static class DevicePropDesc extends PtpDataType implements Serializable {
        // TODO...: implement (not abstract)
    }

    public static class Object extends PtpDataType implements Serializable {
        public byte[] mObject = new byte[0];

        protected void write(PtpTransport.PayloadBuffer out) {
            out.writeObject(mObject);
        }

        protected void read(PtpTransport.PayloadBuffer in) {
            mObject = in.readObject();
        }

        @Override
        public String toString() {
            String objectString = "";
            for (int i = 0; (i < mObject.length) && (i < 16); i++) objectString += String.format("%02x ", mObject[i]);
            if (mObject.length > 16) objectString += "+ " + (mObject.length - 16) + " more bytes";
            return "[Object][Length: " + mObject.length + " {" + objectString + "}]";
        }
    }
}
