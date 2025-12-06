package com.bytedance.performancedemo;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bytedance.performance_sdk.OnPerformanceListener;
import com.bytedance.performance_sdk.PerformanceManager;

public class MainActivity extends AppCompatActivity {

    private TextView tvLog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLog = findViewById(R.id.tv_log);
        Button btnBlock = findViewById(R.id.btn_block);
        Button btnAnr = findViewById(R.id.btn_anr);

        // 1. 初始化 SDK
        PerformanceManager.getInstance().startMonitor(new OnPerformanceListener() {
            @Override
            public void onBlock(long costTime) {
                runOnUiThread(() -> {
                    String msg = "【SDK捕获】发生卡顿！耗时: " + costTime + "ms";
                    tvLog.setText(msg);
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onAnr(String stackTrace) {
                runOnUiThread(() -> {
                    String msg = "【SDK捕获】发生 ANR！\n" + stackTrace;
                    tvLog.setText("检测到ANR，堆栈已打印到控制台");
                    // 真实场景通常会上报服务器，这里打印出来
                    System.out.println("ANR STACK TRACE:\n" + stackTrace);
                });
            }
        });

        // 2. 模拟普通卡顿 (主线程休眠 1秒)
        btnBlock.setOnClickListener(v -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        // 3. 模拟 ANR (主线程休眠 8秒，超过SDK的5秒阈值)
        btnAnr.setOnClickListener(v -> {
            try {
                // 注意：由于点击事件本身就在主线程，这里sleep会导致主线程卡死
                Thread.sleep(8000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }
}