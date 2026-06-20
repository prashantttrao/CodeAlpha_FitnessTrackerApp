package com.codealpha.fitnesstracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS_NAME = "fitness_tracker_storage";
    private static final String LOGS_KEY = "activity_logs";
    private static final int STEP_GOAL = 10000;
    private static final int CALORIE_GOAL = 500;
    private static final int WORKOUT_GOAL = 45;

    private final ArrayList<ActivityLog> logs = new ArrayList<>();
    private final SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("EEE, MMM d", Locale.US);

    private TextView stepsValue;
    private TextView caloriesValue;
    private TextView workoutValue;
    private TextView workoutTypeValue;
    private TextView summaryValue;
    private LinearLayout weeklyBars;
    private LinearLayout stepsGoalRow;
    private LinearLayout caloriesGoalRow;
    private LinearLayout workoutGoalRow;
    private FrameLayout dashboardCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        styleSystemBars();
        loadLogs();
        buildUi();
        renderDashboard(true);
    }

    private void styleSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#F7F8F4"));
        window.setNavigationBarColor(Color.parseColor("#F7F8F4"));
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(backgroundGradient());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(24));
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        header.addView(titleBlock, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText("Fitness");
        title.setTextColor(Color.parseColor("#151715"));
        title.setTextSize(34);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleBlock.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Daily movement, simply tracked.");
        subtitle.setTextColor(Color.parseColor("#70756F"));
        subtitle.setTextSize(15);
        subtitle.setPadding(0, dp(2), 0, 0);
        titleBlock.addView(subtitle);

        Button addButton = circleButton("+");
        addButton.setOnClickListener(v -> showLogDialog());
        header.addView(addButton, new LinearLayout.LayoutParams(dp(54), dp(54)));

        TextView todayChip = new TextView(this);
        todayChip.setText(displayFormat.format(new Date()));
        todayChip.setTextColor(Color.parseColor("#5D635D"));
        todayChip.setTextSize(14);
        todayChip.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        todayChip.setGravity(Gravity.CENTER);
        todayChip.setPadding(dp(14), dp(8), dp(14), dp(8));
        todayChip.setBackground(chipBackground());
        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        chipParams.gravity = Gravity.CENTER_HORIZONTAL;
        chipParams.setMargins(0, dp(18), 0, dp(18));
        root.addView(todayChip, chipParams);

        dashboardCard = new FrameLayout(this);
        dashboardCard.setBackground(cardBackground());
        dashboardCard.setElevation(dp(7));
        dashboardCard.setPadding(dp(20), dp(20), dp(20), dp(20));
        LinearLayout.LayoutParams dashboardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        dashboardParams.setMargins(0, 0, 0, dp(16));
        root.addView(dashboardCard, dashboardParams);

        LinearLayout dashboardContent = new LinearLayout(this);
        dashboardContent.setOrientation(LinearLayout.VERTICAL);
        dashboardCard.addView(dashboardContent);

        summaryValue = new TextView(this);
        summaryValue.setTextColor(Color.parseColor("#151715"));
        summaryValue.setTextSize(23);
        summaryValue.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        summaryValue.setGravity(Gravity.CENTER);
        summaryValue.setPadding(0, 0, 0, dp(18));
        dashboardContent.addView(summaryValue);

        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        dashboardContent.addView(statsRow);

        stepsValue = addStat(statsRow, "Steps", "0", "#19A974");
        caloriesValue = addStat(statsRow, "Calories", "0", "#FF8A3D");
        workoutValue = addStat(statsRow, "Minutes", "0", "#4DA3FF");

        workoutTypeValue = new TextView(this);
        workoutTypeValue.setTextColor(Color.parseColor("#70756F"));
        workoutTypeValue.setTextSize(14);
        workoutTypeValue.setGravity(Gravity.CENTER);
        workoutTypeValue.setPadding(0, dp(18), 0, 0);
        dashboardContent.addView(workoutTypeValue);

        addSectionTitle(root, "Today's Goals");
        stepsGoalRow = progressRow("Steps", STEP_GOAL, "#19A974");
        caloriesGoalRow = progressRow("Calories", CALORIE_GOAL, "#FF8A3D");
        workoutGoalRow = progressRow("Workout", WORKOUT_GOAL, "#4DA3FF");
        root.addView(stepsGoalRow);
        root.addView(caloriesGoalRow);
        root.addView(workoutGoalRow);

        addSectionTitle(root, "Weekly Summary");
        weeklyBars = new LinearLayout(this);
        weeklyBars.setOrientation(LinearLayout.HORIZONTAL);
        weeklyBars.setGravity(Gravity.BOTTOM);
        weeklyBars.setPadding(dp(8), dp(12), dp(8), dp(8));
        weeklyBars.setBackground(cardBackground());
        weeklyBars.setElevation(dp(4));
        root.addView(weeklyBars, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(180)
        ));

        Button logButton = primaryButton("Log Fitness Data");
        logButton.setOnClickListener(v -> showLogDialog());
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
        );
        buttonParams.setMargins(0, dp(18), 0, 0);
        root.addView(logButton, buttonParams);

        setContentView(scrollView);
    }

    private TextView addStat(LinearLayout row, String label, String value, String color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(statBackground(color));
        box.setPadding(dp(8), dp(14), dp(8), dp(14));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        boxParams.setMargins(dp(4), 0, dp(4), 0);
        row.addView(box, boxParams);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(Color.parseColor("#151715"));
        valueView.setTextSize(23);
        valueView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        valueView.setGravity(Gravity.CENTER);
        box.addView(valueView);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(Color.parseColor("#70756F"));
        labelView.setTextSize(12);
        labelView.setGravity(Gravity.CENTER);
        labelView.setPadding(0, dp(4), 0, 0);
        box.addView(labelView);
        return valueView;
    }

    private void addSectionTitle(LinearLayout root, String title) {
        TextView textView = new TextView(this);
        textView.setText(title);
        textView.setTextColor(Color.parseColor("#151715"));
        textView.setTextSize(19);
        textView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(18), 0, dp(10));
        root.addView(textView, params);
    }

    private LinearLayout progressRow(String label, int goal, String color) {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setPadding(dp(16), dp(14), dp(16), dp(14));
        wrapper.setBackground(softCardBackground());
        LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        wrapperParams.setMargins(0, 0, 0, dp(10));
        wrapper.setLayoutParams(wrapperParams);
        wrapper.setTag(label + ":" + goal + ":" + color);
        return wrapper;
    }

    private void fillProgressRow(LinearLayout row, String label, int value, int goal, String color) {
        row.removeAllViews();
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(top);

        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextColor(Color.parseColor("#151715"));
        labelText.setTextSize(15);
        labelText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        top.addView(labelText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueText = new TextView(this);
        valueText.setText(value + " / " + goal);
        valueText.setTextColor(Color.parseColor("#70756F"));
        valueText.setTextSize(13);
        top.addView(valueText);

        FrameLayout track = new FrameLayout(this);
        track.setBackground(progressTrack());
        LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(10)
        );
        trackParams.setMargins(0, dp(10), 0, 0);
        row.addView(track, trackParams);

        View fill = new View(this);
        fill.setBackground(progressFill(color));
        float percent = Math.min(1f, value / (float) goal);
        track.post(() -> track.addView(fill, new FrameLayout.LayoutParams(
                Math.max(dp(8), Math.round(track.getWidth() * percent)),
                FrameLayout.LayoutParams.MATCH_PARENT
        )));
    }

    private void renderDashboard(boolean animate) {
        Totals today = totalsFor(keyFormat.format(new Date()));
        stepsValue.setText(String.valueOf(today.steps));
        caloriesValue.setText(String.valueOf(today.calories));
        workoutValue.setText(String.valueOf(today.minutes));
        workoutTypeValue.setText(today.lastType.isEmpty() ? "No workout logged yet today" : "Last workout: " + today.lastType);
        summaryValue.setText(today.steps >= STEP_GOAL ? "Step goal complete" : "Keep moving toward your goal");

        fillProgressRow(stepsGoalRow, "Steps", today.steps, STEP_GOAL, "#19A974");
        fillProgressRow(caloriesGoalRow, "Calories", today.calories, CALORIE_GOAL, "#FF8A3D");
        fillProgressRow(workoutGoalRow, "Workout", today.minutes, WORKOUT_GOAL, "#4DA3FF");

        renderWeeklyBars();

        if (animate) {
            dashboardCard.setAlpha(0.35f);
            dashboardCard.setScaleX(0.985f);
            dashboardCard.setScaleY(0.985f);
            dashboardCard.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }
    }

    private void renderWeeklyBars() {
        weeklyBars.removeAllViews();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -6);
        int maxSteps = STEP_GOAL;
        ArrayList<Totals> week = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            Totals totals = totalsFor(keyFormat.format(calendar.getTime()));
            week.add(totals);
            maxSteps = Math.max(maxSteps, totals.steps);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Calendar labels = Calendar.getInstance();
        labels.add(Calendar.DAY_OF_YEAR, -6);
        for (int i = 0; i < 7; i++) {
            Totals totals = week.get(i);
            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            weeklyBars.addView(column, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

            TextView value = new TextView(this);
            value.setText(totals.steps > 0 ? String.valueOf(totals.steps) : "-");
            value.setTextColor(Color.parseColor("#70756F"));
            value.setTextSize(10);
            value.setGravity(Gravity.CENTER);
            column.addView(value);

            View bar = new View(this);
            bar.setBackground(progressFill("#19A974"));
            int barHeight = Math.max(dp(10), Math.round(dp(92) * (totals.steps / (float) maxSteps)));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(dp(18), barHeight);
            barParams.setMargins(0, dp(5), 0, dp(8));
            column.addView(bar, barParams);

            TextView day = new TextView(this);
            day.setText(new SimpleDateFormat("E", Locale.US).format(labels.getTime()));
            day.setTextColor(Color.parseColor("#151715"));
            day.setTextSize(11);
            day.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            day.setGravity(Gravity.CENTER);
            column.addView(day);
            labels.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    private void showLogDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(10), dp(20), 0);

        EditText typeInput = input("Exercise type, e.g. Walking");
        EditText stepsInput = numberInput("Steps");
        EditText minutesInput = numberInput("Workout minutes");
        EditText caloriesInput = numberInput("Calories burned");

        box.addView(typeInput, dialogInputParams());
        box.addView(stepsInput, dialogInputParams());
        box.addView(minutesInput, dialogInputParams());
        box.addView(caloriesInput, dialogInputParams());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Log fitness data")
                .setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(view -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.parseColor("#19A974"));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.parseColor("#70756F"));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String type = typeInput.getText().toString().trim();
                int steps = parseNumber(stepsInput);
                int minutes = parseNumber(minutesInput);
                int calories = parseNumber(caloriesInput);

                if (type.isEmpty() && steps == 0 && minutes == 0 && calories == 0) {
                    Toast.makeText(this, "Add at least one fitness detail.", Toast.LENGTH_SHORT).show();
                    return;
                }

                logs.add(new ActivityLog(
                        keyFormat.format(new Date()),
                        type.isEmpty() ? "Activity" : type,
                        steps,
                        minutes,
                        calories
                ));
                saveLogs();
                renderDashboard(true);
                dialog.dismiss();
            });
        });

        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private EditText input(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(16);
        editText.setTextColor(Color.parseColor("#151715"));
        editText.setHintTextColor(Color.parseColor("#9A9E97"));
        editText.setSingleLine(true);
        editText.setBackground(inputBackground());
        editText.setPadding(dp(14), dp(12), dp(14), dp(12));
        return editText;
    }

    private EditText numberInput(String hint) {
        EditText editText = input(hint);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER);
        return editText;
    }

    private int parseNumber(EditText input) {
        String value = input.getText().toString().trim();
        if (value.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private LinearLayout.LayoutParams dialogInputParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(10), 0, dp(8));
        return params;
    }

    private Totals totalsFor(String dateKey) {
        Totals totals = new Totals();
        for (ActivityLog log : logs) {
            if (dateKey.equals(log.dateKey)) {
                totals.steps += log.steps;
                totals.minutes += log.minutes;
                totals.calories += log.calories;
                totals.lastType = log.type;
            }
        }
        return totals;
    }

    private void loadLogs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String stored = prefs.getString(LOGS_KEY, null);
        if (stored == null) {
            seedLogs();
            saveLogs();
            return;
        }
        try {
            JSONArray array = new JSONArray(stored);
            logs.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                logs.add(new ActivityLog(
                        item.getString("date"),
                        item.getString("type"),
                        item.getInt("steps"),
                        item.getInt("minutes"),
                        item.getInt("calories")
                ));
            }
        } catch (Exception ignored) {
            logs.clear();
            seedLogs();
        }
    }

    private void seedLogs() {
        Calendar calendar = Calendar.getInstance();
        int[] sampleSteps = new int[]{4200, 7600, 5100, 9800, 6800, 8300, 2400};
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            logs.add(new ActivityLog(keyFormat.format(calendar.getTime()), "Walking", sampleSteps[6 - i], 25 + i, 160 + (i * 18)));
        }
    }

    private void saveLogs() {
        try {
            JSONArray array = new JSONArray();
            for (ActivityLog log : logs) {
                JSONObject item = new JSONObject();
                item.put("date", log.dateKey);
                item.put("type", log.type);
                item.put("steps", log.steps);
                item.put("minutes", log.minutes);
                item.put("calories", log.calories);
                array.put(item);
            }
            getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(LOGS_KEY, array.toString())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private Button primaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(17);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setBackground(primaryBackground());
        button.setElevation(dp(5));
        return button;
    }

    private Button circleButton(String text) {
        Button button = primaryButton(text);
        button.setTextSize(26);
        return button;
    }

    private GradientDrawable backgroundGradient() {
        return new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#F7F8F4"), Color.parseColor("#EEF8F3")}
        );
    }

    private GradientDrawable cardBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#FFFFFF"), Color.parseColor("#FAFFFC")}
        );
        drawable.setCornerRadius(dp(34));
        drawable.setStroke(dp(1), Color.parseColor("#E2EADF"));
        return drawable;
    }

    private GradientDrawable softCardBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#FDFEFB"));
        drawable.setCornerRadius(dp(20));
        drawable.setStroke(dp(1), Color.parseColor("#E2EADF"));
        return drawable;
    }

    private GradientDrawable statBackground(String color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#F7FAF6"));
        drawable.setCornerRadius(dp(20));
        drawable.setStroke(dp(1), Color.parseColor(color));
        return drawable;
    }

    private GradientDrawable primaryBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#111111"), Color.parseColor("#19A974")}
        );
        drawable.setCornerRadius(dp(18));
        return drawable;
    }

    private GradientDrawable chipBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#DFFFFFFF"));
        drawable.setCornerRadius(dp(18));
        drawable.setStroke(dp(1), Color.parseColor("#E2EADF"));
        return drawable;
    }

    private GradientDrawable progressTrack() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#E6ECE3"));
        drawable.setCornerRadius(dp(10));
        return drawable;
    }

    private GradientDrawable progressFill(String color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(color));
        drawable.setCornerRadius(dp(10));
        return drawable;
    }

    private GradientDrawable inputBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#F7F8F4"));
        drawable.setCornerRadius(dp(16));
        drawable.setStroke(dp(1), Color.parseColor("#E2EADF"));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class ActivityLog {
        final String dateKey;
        final String type;
        final int steps;
        final int minutes;
        final int calories;

        ActivityLog(String dateKey, String type, int steps, int minutes, int calories) {
            this.dateKey = dateKey;
            this.type = type;
            this.steps = steps;
            this.minutes = minutes;
            this.calories = calories;
        }
    }

    private static class Totals {
        int steps;
        int minutes;
        int calories;
        String lastType = "";
    }
}
