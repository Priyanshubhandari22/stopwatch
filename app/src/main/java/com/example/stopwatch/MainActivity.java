package com.example.stopwatch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTimer;
    private Button btnStart, btnPause, btnReset;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    private long startTime = 0;
    private long timeInMilliseconds = 0;
    private long timeSwapBuff = 0;
    private long updatedTime = 0;

    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);

        // Set initial button states
        btnPause.setEnabled(false);
        btnReset.setEnabled(false);

        // Start button click listener
        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startStopwatch();
            }
        });

        // Pause button click listener
        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseStopwatch();
            }
        });

        // Reset button click listener
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetStopwatch();
            }
        });
    }

    private void startStopwatch() {
        startTime = System.currentTimeMillis();
        isRunning = true;

        btnStart.setEnabled(false);
        btnPause.setEnabled(true);
        btnReset.setEnabled(true);

        runnable = new Runnable() {
            @Override
            public void run() {
                timeInMilliseconds = System.currentTimeMillis() - startTime;
                updatedTime = timeSwapBuff + timeInMilliseconds;

                // Calculate time components
                int minutes = (int) (updatedTime / 60000);
                int seconds = (int) ((updatedTime % 60000) / 1000);
                int milliseconds = (int) (updatedTime % 1000);

                // Format the time
                String time = String.format(Locale.getDefault(),
                        "%02d:%02d:%03d", minutes, seconds, milliseconds);

                tvTimer.setText(time);

                // Update every 10 milliseconds for smooth display
                handler.postDelayed(this, 10);
            }
        };

        handler.postDelayed(runnable, 0);
    }

    private void pauseStopwatch() {
        timeSwapBuff += timeInMilliseconds;
        handler.removeCallbacks(runnable);
        isRunning = false;

        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnReset.setEnabled(true);

        btnStart.setText("Resume");
    }

    private void resetStopwatch() {
        handler.removeCallbacks(runnable);
        isRunning = false;

        startTime = 0;
        timeInMilliseconds = 0;
        timeSwapBuff = 0;
        updatedTime = 0;

        tvTimer.setText("00:00:000");

        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnReset.setEnabled(false);

        btnStart.setText("Start");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) {
            pauseStopwatch();
        }
    }
}