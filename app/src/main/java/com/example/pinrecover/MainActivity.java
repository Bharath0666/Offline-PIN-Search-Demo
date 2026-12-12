package com.example.pinrecover;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/**
 * Offline PIN-search demonstration.
 * It compares candidates with a sample PIN entered into this app only.
 * It never reads, clicks, or types into another app.
 */
public class MainActivity extends Activity {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile boolean running = false;
    private Thread searchThread;

    private EditText targetPinInput;
    private EditText startInput;
    private EditText endInput;
    private TextView statusView;
    private TextView attemptsView;
    private ProgressBar progressBar;
    private Button startButton;
    private Button stopButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22));
        root.setBackgroundColor(Color.rgb(248, 249, 252));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("Offline PIN Search Demo");
        title.setTextSize(25f);
        title.setTextColor(Color.rgb(24, 35, 54));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("A local demonstration of checking a numeric PIN range.");
        subtitle.setTextSize(15f);
        subtitle.setTextColor(Color.rgb(83, 94, 112));
        subtitle.setPadding(0, dp(7), 0, dp(18));
        root.addView(subtitle, matchWrap());

        TextView notice = new TextView(this);
        notice.setText("OFFLINE DEMO ONLY\nThe sample PIN and guesses stay inside this app. This tool does not access, unlock, or enter PINs into other apps or files.");
        notice.setTextSize(14f);
        notice.setTextColor(Color.rgb(94, 66, 16));
        notice.setBackgroundColor(Color.rgb(255, 244, 214));
        notice.setPadding(dp(13), dp(12), dp(13), dp(12));
        root.addView(notice, matchWrap());

        addLabel(root, "Sample PIN (4–6 digits)");
        targetPinInput = makeInput("Enter a demo PIN", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        root.addView(targetPinInput, matchWrap());

        addLabel(root, "Start of search range");
        startInput = makeInput("1000", InputType.TYPE_CLASS_NUMBER);
        startInput.setText("1000");
        root.addView(startInput, matchWrap());

        addLabel(root, "End of search range");
        endInput = makeInput("999999", InputType.TYPE_CLASS_NUMBER);
        endInput.setText("999999");
        root.addView(endInput, matchWrap());

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(12), 0, dp(10));
        startButton = new Button(this);
        startButton.setText("Start demo");
        stopButton = new Button(this);
        stopButton.setText("Stop");
        stopButton.setEnabled(false);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        half.setMargins(0, 0, dp(6), 0);
        buttons.addView(startButton, half);
        LinearLayout.LayoutParams secondHalf = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        secondHalf.setMargins(dp(6), 0, 0, 0);
        buttons.addView(stopButton, secondHalf);
        root.addView(buttons, matchWrap());

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1000);
        progressBar.setProgress(0);
        root.addView(progressBar, matchWrap());

        statusView = new TextView(this);
        statusView.setText("Ready. Enter a sample PIN and start the local demo.");
        statusView.setTextSize(16f);
        statusView.setTextColor(Color.rgb(35, 47, 65));
        statusView.setPadding(0, dp(16), 0, dp(7));
        root.addView(statusView, matchWrap());

        attemptsView = new TextView(this);
        attemptsView.setText("Attempts: 0");
        attemptsView.setTextSize(14f);
        attemptsView.setTextColor(Color.rgb(83, 94, 112));
        root.addView(attemptsView, matchWrap());

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { startDemo(); }
        });
        stopButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { stopDemo(); }
        });

        setContentView(scroll);
    }

    private void addLabel(LinearLayout parent, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(14f);
        label.setTextColor(Color.rgb(47, 59, 78));
        label.setPadding(0, dp(15), 0, dp(3));
        parent.addView(label, matchWrap());
    }

    private EditText makeInput(String hint, int inputType) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(16f);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        return input;
    }

    private void startDemo() {
        if (running) return;

        String targetText = targetPinInput.getText().toString().trim();
        String startText = startInput.getText().toString().trim();
        String endText = endInput.getText().toString().trim();

        if (!targetText.matches("[0-9]{4,6}")) {
            statusView.setText("Enter a sample PIN containing 4 to 6 digits.");
            return;
        }

        final int target;
        final int start;
        final int end;
        try {
            target = Integer.parseInt(targetText);
            start = Integer.parseInt(startText);
            end = Integer.parseInt(endText);
        } catch (NumberFormatException ex) {
            statusView.setText("Enter valid numeric values for the PIN range.");
            return;
        }

        if (start < 0 || end > 999999 || start > end) {
            statusView.setText("Use a range from 0 to 999999, with Start less than or equal to End.");
            return;
        }
        if (target < start || target > end) {
            statusView.setText("The sample PIN is outside the selected search range.");
            return;
        }

        final long total = ((long) end - start) + 1L;
        running = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        targetPinInput.setEnabled(false);
        startInput.setEnabled(false);
        endInput.setEnabled(false);
        progressBar.setProgress(0);
        attemptsView.setText("Attempts: 0 / " + total);
        statusView.setText("Searching locally…");

        searchThread = new Thread(new Runnable() {
            @Override public void run() {
                long attempts = 0;
                boolean found = false;
                for (int candidate = start; candidate <= end && running; candidate++) {
                    attempts++;
                    if (candidate == target) {
                        found = true;
                        break;
                    }
                    if (attempts % 5000L == 0L) {
                        final long currentAttempts = attempts;
                        final int percent = (int) Math.min(1000L, (currentAttempts * 1000L) / total);
                        mainHandler.post(new Runnable() {
                            @Override public void run() {
                                progressBar.setProgress(percent);
                                attemptsView.setText("Attempts: " + currentAttempts + " / " + total);
                            }
                        });
                    }
                }

                final long finalAttempts = attempts;
                final boolean wasFound = found;
                final boolean wasStopped = !running && !found;
                mainHandler.post(new Runnable() {
                    @Override public void run() {
                        running = false;
                        startButton.setEnabled(true);
                        stopButton.setEnabled(false);
                        targetPinInput.setEnabled(true);
                        startInput.setEnabled(true);
                        endInput.setEnabled(true);
                        attemptsView.setText("Attempts: " + finalAttempts + " / " + total);
                        if (wasFound) {
                            progressBar.setProgress((int) Math.min(1000L, (finalAttempts * 1000L) / total));
                            statusView.setText("Demo match: " + String.format(Locale.US, "%06d", target) + " (found after " + finalAttempts + " attempts).");
                        } else if (wasStopped) {
                            statusView.setText("Demo stopped. No other app or file was accessed.");
                        } else {
                            progressBar.setProgress(1000);
                            statusView.setText("Range completed. No match was found.");
                        }
                    }
                });
            }
        }, "offline-pin-demo");
        searchThread.start();
    }

    private void stopDemo() {
        running = false;
        statusView.setText("Stopping local demo…");
    }

    @Override
    protected void onDestroy() {
        running = false;
        super.onDestroy();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
