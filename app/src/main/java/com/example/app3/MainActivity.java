package com.example.app3;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // --- Constants for game parameters ---
    private static final int NUM_ANIMALS = 3;
    private static final int INITIAL_SCORE = 100;
    private static final int WIN_BONUS = 10;
    private static final int LOSE_PENALTY = 5;
    private static final int RACE_TICK_INTERVAL_MS = 30;
    private static final int MAX_RANDOM_STEP = 5;

    // --- UI Elements ---
    private final TextView[] scoreTextViews = new TextView[NUM_ANIMALS];
    private final SeekBar[] raceSeekBars = new SeekBar[NUM_ANIMALS];
    private final int[] animalDrawables = {R.drawable.animal1, R.drawable.animal2, R.drawable.animal3};
    private Button playButton;

    // --- Game State ---
    private final int[] scores = new int[NUM_ANIMALS];
    private CountDownTimer raceTimer;
    private boolean isRaceFinished = false;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupViews();
        initializeGame();
        setupRaceTimer();

        playButton.setOnClickListener(v -> startRace());
    }

    private void setupViews() {
        int[] textViewIds = {R.id.tvDiem1, R.id.tvDiem2, R.id.tvDiem3};
        int[] seekBarIds = {R.id.sb1, R.id.sb2, R.id.sb3};

        for (int i = 0; i < NUM_ANIMALS; i++) {
            scoreTextViews[i] = findViewById(textViewIds[i]);
            raceSeekBars[i] = findViewById(seekBarIds[i]);
            raceSeekBars[i].setOnTouchListener((v, event) -> true);
        }
        playButton = findViewById(R.id.btnPlay);
    }

    private void initializeGame() {
        for (int i = 0; i < NUM_ANIMALS; i++) {
            scores[i] = INITIAL_SCORE;
        }
        updateScoreDisplay();
    }

    private void setupRaceTimer() {
        raceTimer = new CountDownTimer(60000, RACE_TICK_INTERVAL_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (isRaceFinished) return;

                Random random = new Random();
                for (int i = 0; i < NUM_ANIMALS; i++) {
                    int randomStep = random.nextInt(MAX_RANDOM_STEP);
                    raceSeekBars[i].setProgress(raceSeekBars[i].getProgress() + randomStep);

                    if (raceSeekBars[i].getProgress() >= raceSeekBars[i].getMax()) {
                        endRace(i);
                        return;
                    }
                }
            }

            @Override
            public void onFinish() {
                if (!isRaceFinished) {
                    playButton.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, "Hết giờ!", Toast.LENGTH_SHORT).show();
                }
            }
        };
    }

    private void startRace() {
        isRaceFinished = false;
        for (SeekBar seekBar : raceSeekBars) {
            seekBar.setProgress(0);
        }
        playButton.setVisibility(View.INVISIBLE);
        raceTimer.start();
    }

    private void endRace(int winnerIndex) {
        isRaceFinished = true;
        raceTimer.cancel();
        playButton.setVisibility(View.VISIBLE);

        // Update scores before showing the dialog
        for (int i = 0; i < NUM_ANIMALS; i++) {
            if (i == winnerIndex) {
                scores[i] += WIN_BONUS;
            } else {
                scores[i] -= LOSE_PENALTY;
            }
        }
        updateScoreDisplay();

        // Create and show the winner dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("CHÚC MỪNG!");

        // Create an ImageView to hold the winner's image
        ImageView winnerImage = new ImageView(this);
        winnerImage.setImageResource(animalDrawables[winnerIndex]);
        winnerImage.setAdjustViewBounds(true);
        builder.setView(winnerImage);

        builder.setMessage("Vật " + (winnerIndex + 1) + " đã chiến thắng!");

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void updateScoreDisplay() {
        for (int i = 0; i < NUM_ANIMALS; i++) {
            scoreTextViews[i].setText(String.valueOf(scores[i]));
        }
    }
}
