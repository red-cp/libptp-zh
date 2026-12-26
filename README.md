# libptp 中文版

Java 实现的 **PTP（Picture Transfer Protocol）** 和 **PTP/IP** 协议库，主要用于通过 Wi-Fi 连接相机，完成设备信息读取、存储查询、文件列表、图片下载和拍照控制。

本项目基于 [Fimagena/libptp](https://github.com/Fimagena/libptp)，在原版基础上增加了中文注释、中文协议文档、Nikon Z50 II 适配以及若干协议健壮性修复。

## 功能

- 通过 TCP 15740 端口实现 PTP/IP 连接
- 支持命令通道和事件通道
- 支持以下 PTP 操作：
  - `GetDeviceInfo`
  - `OpenSession` / `CloseSession`
  - `GetStorageIDs` / `GetStorageInfo`
  - `GetNumObjects`
  - `GetObjectHandles`
  - `GetObjectInfo`
  - `GetObject` / `GetThumb`
  - `InitiateCapture`
- 增加 Nikon Z50 II 相关支持：
  - STA 主机注册：`0x952B` / `0x935A`
  - 私有拍照：`0x9207 InitiateCaptureRecInMedia`
  - 遥控模式进入/退出：`0x90C2` / `0x9435`
  - STA 模式下通过 `0x9530 GetPartialImage` 获取预览图/缩略图
- 修复空数据阶段和错误响应处理问题，能够正确接收相机返回的错误码

## 支持范围与限制

- 传输层目前只实现了 **PTP/IP**，USB 传输尚未实现。
- 当前主要实测设备：**Nikon Z50 II，固件 V1.03**。
- 部分 PTP 操作尚未实现，例如：
  - `DeleteObject`
  - `SendObjectInfo` / `SendObject`
  - `FormatStore`
  - `ResetDevice`
  - 设备属性读写相关操作
  - `MoveObject` / `CopyObject`
  - `GetPartialObject`
  - `InitiateOpenCapture`

### Nikon STA 模式说明

相机通过路由器/手机热点作为 STA 客户端连接时：

1. 首次连接必须先完成主机注册，否则相机可能停在注册向导中，只开放基础操作。
2. STA「连接到电脑」模式下，Nikon 固件会锁定部分标准对象命令：
   - `GetObjectInfo`
   - `GetThumb`
   - `GetObject`
   - `GetPartialObject`
   - `GetObjectPropList`

   这些命令可能返回 `0x200F AccessDenied`。

3. 当前代码在 `GetThumb` 失败时会自动尝试 Nikon 私有 `0x9530 GetPartialImage` 获取预览图。
4. 如果希望使用标准 `GetObjectInfo` / `GetThumb` / `GetObject`，建议使用相机 AP 模式（相机自建热点，通常 IP 为 `192.168.1.1`）。

更详细的 Nikon Z50 II 实测记录见 [`src/site/nikon.txt`](src/site/nikon.txt)。

## 项目结构

```text
src/
  main/com/fimagena/libptp/            核心库代码
  test/com/fimagena/libptp/PtpTester.java  手工测试入口
  site/
    图片传输协议（PTP）PIMA 15740-2000.md  PTP 标准中文翻译
    nikon.txt                           Nikon Z50 II 实测问题记录
LICENSE.txt                             LGPL 2.1 许可证
```

## 构建与运行

项目使用 **JDK 8**，没有 Maven/Gradle，直接用 `javac` 或用 IntelliJ 打开仓库根目录即可。

### 编译主库

```bash
javac --release 8 -encoding UTF-8 -d out/production/libptp-master-zh $(find src/main -name '*.java')
```

### 编译测试入口

```bash
javac --release 8 -encoding UTF-8 -cp out/production/libptp-master-zh -d out/test/libptp-master-zh src/test/com/fimagena/libptp/PtpTester.java
```

> 这里加 `--release 8` 是为了兼容 JDK 8。  
> 如果命令行默认 `javac` 是 JDK 25，不加会生成 major version 69 的 class 文件，IntelliJ 用 JDK 8 运行时会报“类文件具有错误的版本 69.0，应为 52.0”。  
> 如果直接使用 JDK 8 自带的 `javac`，则不需要 `--release 8`。

### 运行

```bash
java -cp "out/test/libptp-master-zh;out/production/libptp-master-zh" com.fimagena.libptp.PtpTester 192.168.1.1
```

- 参数为相机 IP，可省略，默认使用 `PtpTester` 中配置的地址。
- 相机 AP 模式通常为 `192.168.1.1`。
- 相机 STA 模式使用路由器分配给相机的 IP。

运行前请确保相机已经打开 PTP/IP 或对应的 Wi-Fi 连接模式。

## 简单使用示例

```java
InetAddress ip = InetAddress.getByName("192.168.1.1");
short[] guid = new short[]{
        0, 0, 0, 0, 0, 0, 0, 0,
        (short) 0xff, (short) 0xff, 0, 0, 0, 0, 0, 0
};

PtpTransport transport = new PtpIpConnection();
PtpConnection connection = new PtpConnection(transport);

connection.connect(
        new PtpIpConnection.PtpIpAddress(ip),
        new PtpIpConnection.PtpIpHostId(guid, "MyName.name", 1, 1));

PtpSession session = connection.openSession();

// 设备信息在 connect() 阶段已经获取并缓存
PtpDataType.DeviceInfoDataSet info = session.getConnection().getDeviceInfo();
System.out.println(info);

PtpDataType.StorageID[] storageIds = session.getStorageIDs();
PtpDataType.StorageInfoDataSet storageInfo = session.getStorageInfo(storageIds[0]);

connection.close();
```

## 注意事项

- `PtpTester` 中的 GUID 是占位值，大多数相机不强制校验。
- 相机可能同时只允许一个 PTP/IP 客户端连接，调试前先断开其他 App 或软件。
- 拍照流程建议顺序：连接 → 打开会话 → 拍照 → 退出遥控模式 → 查询存储/下载。
- 协议层修改依赖真实相机验证，仓库内没有模拟设备的测试设施。

## 许可证

本项目基于 Fimagena/libptp，遵循 **GNU Lesser General Public License v2.1（LGPL-2.1）**。

- 原始版权归 Fimagena 所有。
- 本项目包含中文翻译、注释、Nikon Z50 II 适配和问题修复等修改。
- 完整许可证文本见 [`LICENSE.txt`](LICENSE.txt)。
- 分发本项目时请保留原始版权声明和许可证文件，不要移除源码中的 LGPL 文件头。


