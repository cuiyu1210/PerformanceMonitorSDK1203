package com.bytedance.performance_sdk;


import android.os.Looper;
import android.util.Log;
import android.util.Printer;

public class FluencyMonitor implements Printer {

    private long startTime = 0;
    private final long blockThresholdMillis; // 卡顿阈值
    private OnPerformanceListener listener;
    private boolean isMonitoring = false;

    public FluencyMonitor(long blockThresholdMillis) {
        this.blockThresholdMillis = blockThresholdMillis;
    }

    public void setListener(OnPerformanceListener listener) {
        this.listener = listener;
    }

    public void start() {
        if (isMonitoring) return;
        // 核心黑科技：接管主线程 Looper 的打印器
        Looper.getMainLooper().setMessageLogging(this);
        isMonitoring = true;
    }

    public void stop() {
        Looper.getMainLooper().setMessageLogging(null);
        isMonitoring = false;
    }

    @Override
    public void println(String x) {
        // x 的格式通常是 ">>>>> Dispatching to..." 或 "<<<<< Finished to..."
        if (x.startsWith(">>>>> Dispatching")) {
            // 消息开始处理，记录时间
            startTime = System.currentTimeMillis();
        } else if (x.startsWith("<<<<< Finished")) {
            // 消息处理结束，计算耗时
            long endTime = System.currentTimeMillis();
            long cost = endTime - startTime;

            if (cost > blockThresholdMillis) {
                // 耗时超过阈值，判定为卡顿
                Log.w("FluencyMonitor", "检测到卡顿, 耗时: " + cost + "ms");
                if (listener != null) {
                    listener.onBlock(cost);
                }
            }
        }
    }
}
