package com.bytedance.performance_sdk;


public class PerformanceManager {

    private static PerformanceManager instance;
    private FluencyMonitor fluencyMonitor;
    private AnrMonitor anrMonitor;

    private PerformanceManager() {
        // 初始化两个监控器
        // 设定卡顿阈值为 200ms (16ms是流畅，超过200ms人眼会有明显掉帧感)
        fluencyMonitor = new FluencyMonitor(200);
        anrMonitor = new AnrMonitor();
    }

    public static synchronized PerformanceManager getInstance() {
        if (instance == null) {
            instance = new PerformanceManager();
        }
        return instance;
    }

    // 初始化并开始监控
    public void startMonitor(OnPerformanceListener listener) {
        // 设置监听器
        fluencyMonitor.setListener(listener);
        anrMonitor.setListener(listener);

        // 启动
        fluencyMonitor.start();
        anrMonitor.startMonitor();
    }

    public void stopMonitor() {
        fluencyMonitor.stop();
        // 停止ANR线程逻辑比较复杂，这里简化处理，Demo级别暂不实现线程销毁
    }
}
