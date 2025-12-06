# PerformanceWatchDog SDK

![Language](https://img.shields.io/badge/Language-Java-orange.svg) ![Platform](https://img.shields.io/badge/Platform-Android-green.svg) ![MinSDK](https://img.shields.io/badge/MinSDK-21-blue.svg)

## 项目介绍
PerformanceWatchDog 是一个轻量级的 Android 客户端性能监控方案，采用模块化设计，旨在探测并定位开发过程中的 **UI 卡顿 (Block)** 和 **ANR (Application Not Responding)** 问题。

本项目将监控逻辑封装为独立 SDK (`performance-sdk`)，与业务逻辑解耦，通过非侵入式的方式接入宿主 App。

## 核心功能与技术实现

### 1. 流畅度监控 (Fluency Monitor)
不依赖 `Choreographer` 帧率检测，而是采用更底层的 Looper Printer 方案，能够精准定位导致卡顿的具体消息处理耗时。

* **实现原理**：利用 `Looper.getMainLooper().setMessageLogging(Printer)` 接管主线程日志。
* **检测逻辑**：计算 `dispatchMessage` 方法执行前后的时间差。
* **阈值**：默认为 **200ms**（超过此处理时间即视为卡顿）。

### 2. ANR 监控 (ANR Watchdog)
采用“看门狗”机制在独立线程中运行，不干扰主线程正常逻辑。

* **实现原理**：
    1.  启动独立线程 `AnrMonitor`。
    2.  采用轮询机制，每隔 **5秒** 向主线程 Handler 发送一个重置标记的任务。
    3.  若主线程卡死（阻塞），无法处理该任务，导致标记未被重置。
    4.  子线程检测到超时，判定为 ANR，自动抓取并输出主线程当前的堆栈信息 (StackTrace)。

## 工程结构
```text
PerformanceDemo
├── app/                  # 演示模块：包含模拟卡顿(Sleep 1s)和ANR(Sleep 8s)的测试用例
└── performance-sdk/      # 核心模块：包含 FluencyMonitor 和 AnrMonitor 实现代码
快速接入
1. 环境要求
Android Studio Ladybug | 2024.2.1 或更高版本
Gradle 8.x
Java 8+

2. 初始化 SDK
建议在 Application 或 MainActivity 的初始化阶段调用：
// 启动性能监控
PerformanceManager.getInstance().startMonitor(new OnPerformanceListener() {
    @Override
    public void onBlock(long costTime) {
        // 回调：主线程发生卡顿
        Log.w("Performance", "检测到卡顿，耗时: " + costTime + "ms");
    }

    @Override
    public void onAnr(String stackTrace) {
        // 回调：发生 ANR
        Log.e("Performance", "检测到 ANR！堆栈信息如下:\n" + stackTrace);
    }
});