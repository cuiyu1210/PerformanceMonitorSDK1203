package com.bytedance.performance_sdk;


import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public class AnrMonitor extends Thread {

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final long timeoutInterval = 5000; // ANR 标准通常是5秒
    private volatile boolean isResponse = false; // 标志位
    private OnPerformanceListener listener;
    private boolean isRunning = false;

    // 定期向主线程发送的任务
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            isResponse = true; // 主线程成功执行了，修改标志位
        }
    };

    public void setListener(OnPerformanceListener listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        isRunning = true;
        while (isRunning) {
            isResponse = false;
            // 1. 向主线程发送一个任务
            mainHandler.post(ticker);

            // 2. 子线程休眠5秒
            try {
                Thread.sleep(timeoutInterval);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // 3. 醒来检查标志位
            if (!isResponse) {
                // 如果5秒后 isResponse 依然是 false，说明主线程没能执行 ticker，发生了 ANR
                Log.e("AnrMonitor", "检测到 ANR!");
                if (listener != null) {
                    // 获取主线程当前的堆栈信息，帮助定位问题
                    listener.onAnr(getMainThreadStackTrace());
                }
            }
        }
    }

    private String getMainThreadStackTrace() {
        StringBuilder sb = new StringBuilder();
        StackTraceElement[] stackTrace = Looper.getMainLooper().getThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }

    public void startMonitor() {
        this.start();
    }
}
