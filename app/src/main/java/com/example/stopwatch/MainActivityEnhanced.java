package com.example.stopwatch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivityEnhanced extends AppCompatActivity {

    private TextView tvTimer;
    private Button btnStart, btnPause, btnReset, btnLap;
    private RecyclerView recyclerView;
    private LapAdapter lapAdapter;
    private List<String> lapTimes;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    private long startTime = 0;
    private long timeInMilliseconds = 0;
    private long timeSwapBuff = 0;
    private long updatedTime = 0;
    private long lapStartTime = 0;
    private int lapCount = 0;

    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_enhanced);

        initializeViews();
        setupRecyclerView();
        setClickListeners();
        updateButtonStates(false, false, false, false);
    }

    private void initializeViews() {
        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnLap = findViewById(R.id.btnLap);
        recyclerView = findViewById(R.id.recyclerView);
    }

    private void setupRecyclerView() {
        lapTimes = new ArrayList<>();
        lapAdapter = new LapAdapter(lapTimes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(lapAdapter);
    }

    private void setClickListeners() {
        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startStopwatch();
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseStopwatch();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetStopwatch();
            }
        });

        btnLap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recordLap();
            }
        });
    }

    private void startStopwatch() {
        startTime = System.currentTimeMillis();
        lapStartTime = updatedTime;
        isRunning = true;

        updateButtonStates(false, true, true, true);
        btnStart.setText("Resume");

        runnable = new Runnable() {
            @Override
            public void run() {
                timeInMilliseconds = System.currentTimeMillis() - startTime;
                updatedTime = timeSwapBuff + timeInMilliseconds;

                int minutes = (int) (updatedTime / 60000);
                int seconds = (int) ((updatedTime % 60000) / 1000);
                int milliseconds = (int) (updatedTime % 1000);

                String time = String.format(Locale.getDefault(),
                        "%02d:%02d:%03d", minutes, seconds, milliseconds);

                tvTimer.setText(time);
                handler.postDelayed(this, 10);
            }
        };

        handler.postDelayed(runnable, 0);
    }

    private void pauseStopwatch() {
        timeSwapBuff += timeInMilliseconds;
        handler.removeCallbacks(runnable);
        isRunning = false;

        updateButtonStates(true, false, true, false);
    }

    private void resetStopwatch() {
        handler.removeCallbacks(runnable);
        isRunning = false;

        startTime = 0;
        timeInMilliseconds = 0;
        timeSwapBuff = 0;
        updatedTime = 0;
        lapStartTime = 0;
        lapCount = 0;

        tvTimer.setText("00:00:000");
        lapTimes.clear();
        lapAdapter.notifyDataSetChanged();

        updateButtonStates(true, false, false, false);
        btnStart.setText("Start");
    }

    private void recordLap() {
        lapCount++;
        long lapTime = updatedTime - lapStartTime;
        lapStartTime = updatedTime;

        int minutes = (int) (lapTime / 60000);
        int seconds = (int) ((lapTime % 60000) / 1000);
        int milliseconds = (int) (lapTime % 1000);

        String lapTimeStr = String.format(Locale.getDefault(),
                "Lap %d: %02d:%02d:%03d", lapCount, minutes, seconds, milliseconds);

        lapTimes.add(0, lapTimeStr); // Add to top
        lapAdapter.notifyDataSetChanged();
    }

    private void updateButtonStates(boolean startEnabled, boolean pauseEnabled,
                                    boolean resetEnabled, boolean lapEnabled) {
        btnStart.setEnabled(startEnabled);
        btnPause.setEnabled(pauseEnabled);
        btnReset.setEnabled(resetEnabled);
        btnLap.setEnabled(lapEnabled);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) {
            pauseStopwatch();
        }
    }
}