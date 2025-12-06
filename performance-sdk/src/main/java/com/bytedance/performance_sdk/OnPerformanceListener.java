package com.bytedance.performance_sdk;


public interface OnPerformanceListener {
    // 当发生卡顿时回调，costTime是卡顿耗时
    void onBlock(long costTime);
    // 当发生ANR时回调
    void onAnr(String stackTrace);
}
