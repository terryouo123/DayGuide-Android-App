package com.weatherappproject;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TimetableFragment extends Fragment {

    private TableLayout tableLayout;
    private TextView clockTextView;
    private Button addButton;
    private Handler clockHandler = new Handler();
    private Runnable clockRunnable;

    private final String[] days = {
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
    };

    private List<String> timeLabels = new ArrayList<>();
    private List<String[]> cellData = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timetable, container, false);
        tableLayout = view.findViewById(R.id.timetableTable);
        clockTextView = view.findViewById(R.id.clockTextView);
        addButton = view.findViewById(R.id.addButton);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            initDefaultData();
        }

        buildTable();

        addButton.setOnClickListener(v -> showAddTimeSlotDialog());

        Button readmeButton = view.findViewById(R.id.readmeButton);
        readmeButton.setOnClickListener(v -> showReadmeDialog());

        resetAllAlarms();
        startClock();
    }

    private void showReadmeDialog() {
        // First check if the string resource exists
        String readmeContent = getString(R.string.readme_text);
        if (readmeContent == null || readmeContent.isEmpty()) {
            Toast.makeText(requireContext(), "README text is missing. Please add it to strings.xml", Toast.LENGTH_LONG).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("📖 README - User Guide");

        TextView textView = new TextView(requireContext());
        textView.setText(readmeContent);
        textView.setPadding(40, 40, 40, 40);
        textView.setTextIsSelectable(true);
        textView.setTextSize(12);  // Slightly smaller for better readability

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(textView);

        builder.setView(scrollView);
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    private void initDefaultData() {
        timeLabels.add("8am");
        timeLabels.add("9am");
        timeLabels.add("10am");
        timeLabels.add("11am");
        timeLabels.add("12pm");

        for (int i = 0; i < timeLabels.size(); i++) {
            String[] row = new String[days.length];
            for (int j = 0; j < days.length; j++) {
                row[j] = "";
            }
            cellData.add(row);
        }
    }

    private void buildTable() {
        tableLayout.removeAllViews();

        // 標題列
        TableRow headerRow = new TableRow(getContext());
        TextView corner = new TextView(getContext());
        corner.setText("");
        corner.setPadding(8, 8, 8, 8);
        corner.setBackgroundResource(android.R.drawable.editbox_background);
        headerRow.addView(corner);

        for (String day : days) {
            TextView dayView = new TextView(getContext());
            dayView.setText(day);
            dayView.setPadding(8, 8, 8, 8);
            dayView.setTypeface(null, android.graphics.Typeface.BOLD);
            dayView.setBackgroundResource(android.R.drawable.editbox_background);
            headerRow.addView(dayView);
        }

        TextView actionHeader = new TextView(getContext());
        actionHeader.setText("");
        actionHeader.setPadding(8, 8, 8, 8);
        actionHeader.setBackgroundResource(android.R.drawable.editbox_background);
        headerRow.addView(actionHeader);

        tableLayout.addView(headerRow);

        // 資料列
        for (int row = 0; row < timeLabels.size(); row++) {
            TableRow tableRow = new TableRow(getContext());

            TextView timeView = new TextView(getContext());
            timeView.setText(timeLabels.get(row));
            timeView.setPadding(8, 8, 8, 8);
            timeView.setTypeface(null, android.graphics.Typeface.BOLD);
            timeView.setBackgroundResource(android.R.drawable.editbox_background);
            timeView.setTag(R.id.row_tag, row);
            timeView.setTag(R.id.col_tag, -1);
            timeView.setOnClickListener(v -> {
                int r = (int) v.getTag(R.id.row_tag);
                editTimeLabel(r);
            });
            tableRow.addView(timeView);

            String[] rowData = cellData.get(row);
            for (int col = 0; col < days.length; col++) {
                TextView cell = new TextView(getContext());
                cell.setText(rowData[col]);
                cell.setPadding(8, 8, 8, 8);
                cell.setBackgroundResource(android.R.drawable.editbox_background);
                cell.setTag(R.id.row_tag, row);
                cell.setTag(R.id.col_tag, col);

                cell.setOnClickListener(v -> {
                    int r = (int) v.getTag(R.id.row_tag);
                    int c = (int) v.getTag(R.id.col_tag);
                    showEditDialog(r, c, (TextView) v);
                });

                tableRow.addView(cell);
            }

            Button deleteBtn = new Button(getContext());
            deleteBtn.setText("❌");
            deleteBtn.setPadding(8, 8, 8, 8);
            deleteBtn.setTag(R.id.row_tag, row);
            deleteBtn.setOnClickListener(v -> {
                int r = (int) v.getTag(R.id.row_tag);
                deleteTimeSlot(r);
            });
            tableRow.addView(deleteBtn);

            tableLayout.addView(tableRow);
        }
    }

    private void editTimeLabel(int row) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit time label");

        final EditText input = new EditText(getContext());
        input.setText(timeLabels.get(row));
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newLabel = input.getText().toString().trim();
            if (!newLabel.isEmpty()) {
                timeLabels.set(row, newLabel);
                String[] rowData = cellData.get(row);
                for (int col = 0; col < days.length; col++) {
                    if (rowData[col] != null && !rowData[col].trim().isEmpty()) {
                        AlarmScheduler.setAlarm(requireContext(), row, col, newLabel, rowData[col]);
                    }
                }
                buildTable();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showAddTimeSlotDialog() {
        if (timeLabels.size() >= 10) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Tips")
                    .setMessage("Only can add 10 time period maximum")
                    .setPositiveButton("Confirm", null)
                    .show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Add time period");

        final EditText input = new EditText(getContext());
        input.setHint("Please enter time label (e.g. 2pm)");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String newLabel = input.getText().toString().trim();
            if (!newLabel.isEmpty()) {
                addTimeSlot(newLabel);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void addTimeSlot(String label) {
        timeLabels.add(label);
        String[] newRow = new String[days.length];
        for (int i = 0; i < days.length; i++) {
            newRow[i] = "";
        }
        cellData.add(newRow);
        buildTable();
    }

    private void deleteTimeSlot(int row) {
        for (int col = 0; col < days.length; col++) {
            AlarmScheduler.cancelAlarm(requireContext(), row, col);
        }
        timeLabels.remove(row);
        cellData.remove(row);
        buildTable();
    }

    private void showEditDialog(final int row, final int col, final TextView textView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Enter your lesson on " + days[col] + " " + timeLabels.get(row));

        final EditText input = new EditText(getContext());
        input.setText(cellData.get(row)[col]);
        input.setSelection(input.getText().length());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newText = input.getText().toString();
            cellData.get(row)[col] = newText;
            textView.setText(newText);
            if (newText != null && !newText.trim().isEmpty()) {
                AlarmScheduler.setAlarm(requireContext(), row, col, timeLabels.get(row), newText);
            } else {
                AlarmScheduler.cancelAlarm(requireContext(), row, col);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void resetAllAlarms() {
        for (int row = 0; row < timeLabels.size(); row++) {
            String[] rowData = cellData.get(row);
            for (int col = 0; col < days.length; col++) {
                if (rowData[col] != null && !rowData[col].trim().isEmpty()) {
                    AlarmScheduler.setAlarm(requireContext(), row, col, timeLabels.get(row), rowData[col]);
                }
            }
        }
    }

    private void startClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                updateClock();
                clockHandler.postDelayed(this, 1000);
            }
        };
        clockHandler.post(clockRunnable);
    }

    private void updateClock() {
        Calendar hkCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong"));
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Hong_Kong"));
        String currentTime = sdf.format(hkCal.getTime());
        clockTextView.setText(currentTime);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList("timeLabels", new ArrayList<>(timeLabels));

        ArrayList<String> rows = new ArrayList<>();
        for (String[] row : cellData) {
            StringBuilder sb = new StringBuilder();
            for (String cell : row) {
                sb.append(cell).append("␟");
            }
            rows.add(sb.toString());
        }
        outState.putStringArrayList("cellData", rows);
    }

    private void restoreState(Bundle savedInstanceState) {
        timeLabels = savedInstanceState.getStringArrayList("timeLabels");
        if (timeLabels == null) timeLabels = new ArrayList<>();

        ArrayList<String> rows = savedInstanceState.getStringArrayList("cellData");
        cellData = new ArrayList<>();
        if (rows != null) {
            for (String rowStr : rows) {
                String[] cells = rowStr.split("␟", -1);
                String[] fullRow = new String[days.length];
                for (int i = 0; i < days.length; i++) {
                    if (i < cells.length) fullRow[i] = cells[i];
                    else fullRow[i] = "";
                }
                cellData.add(fullRow);
            }
        }

        if (timeLabels.isEmpty() || cellData.isEmpty()) {
            initDefaultData();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        clockHandler.removeCallbacksAndMessages(null);
    }
}