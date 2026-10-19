package com.example.studybuddy;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddSessionActivity extends AppCompatActivity {

    private static final int[] REMINDER_MINUTES = {0, 1, 5, 10, 30, 60};

    private EditText etSubject, etLocation;
    private TextView tvDate, tvTime;
    private Spinner spReminder;
    private String selectedDate = null;
    private String selectedTime = null;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_session);
        UiUtils.applySystemBarPadding(findViewById(R.id.addRoot));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.add_session_title);
        }

        db = new DatabaseHelper(this);
        etSubject = findViewById(R.id.etSubject);
        etLocation = findViewById(R.id.etLocation);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        spReminder = findViewById(R.id.spReminder);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.reminder_options, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spReminder.setAdapter(spinnerAdapter);
        spReminder.setSelection(3);

        findViewById(R.id.btnPickDate).setOnClickListener(v -> pickDate());
        findViewById(R.id.btnPickTime).setOnClickListener(v -> pickTime());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveSession());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            tvDate.setText(selectedDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void pickTime() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            selectedTime = String.format(Locale.US, "%02d:%02d", hour, minute);
            tvTime.setText(selectedTime);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void saveSession() {
        String subject = etSubject.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (subject.isEmpty()) {
            etSubject.setError(getString(R.string.err_subject));
            return;
        }
        if (location.isEmpty()) {
            etLocation.setError(getString(R.string.err_location));
            return;
        }
        if (selectedDate == null || selectedTime == null) {
            Toast.makeText(this, R.string.err_datetime, Toast.LENGTH_SHORT).show();
            return;
        }

        StudySession session = new StudySession(0, subject, selectedDate, selectedTime, location, false);
        if (session.getStartMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.err_past, Toast.LENGTH_SHORT).show();
            return;
        }

        long id = db.addSession(session);
        if (id == -1) {
            Toast.makeText(this, R.string.err_save, Toast.LENGTH_SHORT).show();
            return;
        }
        session.setId((int) id);

        int minutes = REMINDER_MINUTES[spReminder.getSelectedItemPosition()];
        if (minutes == 0) {
            Toast.makeText(this, R.string.saved_msg, Toast.LENGTH_SHORT).show();
        } else if (ReminderScheduler.schedule(this, session, minutes)) {
            Toast.makeText(this, getString(R.string.saved_with_reminder, minutes), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.saved_reminder_passed, Toast.LENGTH_LONG).show();
        }
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
