package com.example.studybuddy;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SessionAdapter.SessionActionListener {

    private static final int REQ_NOTIFICATIONS = 100;

    private DatabaseHelper db;
    private SessionAdapter adapter;
    private EditText etSearch;
    private Button btnFilterDate;
    private TextView tvEmpty, tvCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        UiUtils.applySystemBarPadding(findViewById(R.id.mainRoot));

        db = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearch);
        btnFilterDate = findViewById(R.id.btnFilterDate);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCount = findViewById(R.id.tvCount);
        ListView lvSessions = findViewById(R.id.lvSessions);

        adapter = new SessionAdapter(this, this);
        lvSessions.setAdapter(adapter);

        findViewById(R.id.btnAddSession).setOnClickListener(v ->
                startActivity(new Intent(this, AddSessionActivity.class)));

        btnFilterDate.setOnClickListener(v -> {
            if (etSearch.length() > 0) {
                etSearch.setText("");
            } else {
                showDateFilter();
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { loadSessions(); }
        });

        ReminderScheduler.createChannel(this);
        askNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSessions();
    }

    private void loadSessions() {
        String keyword = etSearch.getText().toString().trim();
        List<StudySession> sessions = db.getSessions(keyword);
        adapter.setSessions(sessions);

        tvEmpty.setVisibility(sessions.isEmpty() ? View.VISIBLE : View.GONE);
        tvEmpty.setText(keyword.isEmpty() ? R.string.empty_list : R.string.no_results);
        tvCount.setText(getString(R.string.session_count, sessions.size()));
        btnFilterDate.setText(keyword.isEmpty() ? R.string.filter_date : R.string.clear);
    }

    private void showDateFilter() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                etSearch.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
        }
    }

    @Override
    public void onJoinToggle(StudySession session) {
        boolean joined = !session.isJoined();
        db.setJoined(session.getId(), joined);
        Toast.makeText(this, joined ? R.string.joined_msg : R.string.left_msg, Toast.LENGTH_SHORT).show();
        loadSessions();
    }

    @Override
    public void onShare(StudySession session) {
        String text = getString(R.string.share_text, session.getSubject(),
                session.getDate(), session.getTime(), session.getLocation());
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.share_via)));
    }

    @Override
    public void onDelete(StudySession session) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, session.getSubject()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    ReminderScheduler.cancel(this, session.getId());
                    db.deleteSession(session.getId());
                    loadSessions();
                    Toast.makeText(this, R.string.deleted_msg, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
