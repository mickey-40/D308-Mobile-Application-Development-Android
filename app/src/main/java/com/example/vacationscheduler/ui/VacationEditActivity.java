package com.example.vacationscheduler.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.os.Build;
import android.content.pm.PackageManager;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;


import com.example.vacationscheduler.R;
import com.example.vacationscheduler.data.entity.Vacation;
import com.example.vacationscheduler.alerts.AlarmScheduler;
import com.example.vacationscheduler.util.NotificationHelper;


import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class VacationEditActivity extends AppCompatActivity {

    private EditText titleInput, hotelInput, startInput, endInput;
    private VacationViewModel viewModel;
    private long vacationId = -1L;           // -1 means creating a new one
    private static final int REQ_NOTIF = 1001;
    @Nullable private Vacation current;      // populated when editing

    @Override public boolean onSupportNavigateUp() { onBackPressed(); return true; }


    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        REQ_NOTIF
                );
            }
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ensureNotificationPermission();
        NotificationHelper.ensureChannel(this);

        titleInput = findViewById(R.id.titleInput);
        hotelInput = findViewById(R.id.hotelInput);
        startInput = findViewById(R.id.startDateInput);
        endInput   = findViewById(R.id.endDateInput);
        Button save = findViewById(R.id.saveButton);

        viewModel = new ViewModelProvider(this).get(VacationViewModel.class);

        // If launched with an id, we're editing
        vacationId = getIntent().getLongExtra("vacationId", -1L);
        if (vacationId != -1L) {
            viewModel.get(vacationId).observe(this, v -> {
                if (v != null) {
                    current = v;
                    titleInput.setText(v.title);
                    hotelInput.setText(v.hotel);
                    startInput.setText(v.startDate != null ? v.startDate.toString() : "");
                    endInput.setText(v.endDate != null ? v.endDate.toString() : "");
                }
            });
        }

        save.setOnClickListener(v -> onSave());
//Test Notification
//        findViewById(R.id.testNotifBtn).setOnClickListener(v -> {
//            // Schedule a test alarm 10 seconds from now
//            String title = titleInput.getText().toString().trim();
//            if (title.isEmpty()) title = "Vacation";
//            com.example.vacationscheduler.alerts.AlarmScheduler.scheduleTestInSeconds(
//                    this, title + " (test)", 10);
//            android.widget.Toast.makeText(this, "Test alert in ~10s", android.widget.Toast.LENGTH_SHORT).show();
//        });


        findViewById(R.id.setStartAlertBtn).setOnClickListener(v -> {
            if (vacationId == -1L) { // must exist to have stable id
                Toast.makeText(this, "Save the vacation first", Toast.LENGTH_SHORT).show();
                return;
            }
            LocalDate start = parseDateOrError(startInput.getText().toString().trim(), startInput);
            if (start == null) return;
            AlarmScheduler.scheduleVacationAlert(this, titleInput.getText().toString().trim(), start, "starting", (int) (vacationId * 2));
            Toast.makeText(this, "Start alert set", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.setEndAlertBtn).setOnClickListener(v -> {
            if (vacationId == -1L) {
                Toast.makeText(this, "Save the vacation first", Toast.LENGTH_SHORT).show();
                return;
            }
            LocalDate end = parseDateOrError(endInput.getText().toString().trim(), endInput);
            if (end == null) return;
            AlarmScheduler.scheduleVacationAlert(this, titleInput.getText().toString().trim(), end, "ending", (int) (vacationId * 2 + 1));
            Toast.makeText(this, "End alert set", Toast.LENGTH_SHORT).show();
        });


        findViewById(R.id.manageExcursionsBtn).setOnClickListener(v -> {
            if (vacationId == -1L) {  // creating—save first
                Toast.makeText(this, "Save the vacation first", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, ExcursionListActivity.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
        });

        findViewById(R.id.shareBtn).setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String hotel = hotelInput.getText().toString().trim();
            String s = startInput.getText().toString().trim();
            String e = endInput.getText().toString().trim();

            String body = "Vacation: " + title +
                    "\nHotel: " + hotel +
                    "\nStart: " + s +
                    "\nEnd: " + e;

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, "Vacation Details: " + title);
            share.putExtra(Intent.EXTRA_TEXT, body);
            startActivity(Intent.createChooser(share, "Share via"));
        });

        findViewById(R.id.deleteVacationBtn).setOnClickListener(v -> {
            // You can only delete an existing vacation
            if (vacationId == -1L || current == null) {
                Toast.makeText(this, "Save the vacation before deleting", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Delete Vacation")
                    .setMessage("Are you sure you want to delete this vacation?")
                    .setPositiveButton("Delete", (d, which) -> {
                        // If your ViewModel.delete expects (Vacation, DeleteCallback)
                        viewModel.delete(current, (deleted, msg) -> runOnUiThread(() -> {
                            Toast.makeText(this,
                                    deleted ? "Vacation deleted" : (msg != null ? msg : "Unable to delete"),
                                    Toast.LENGTH_SHORT).show();
                            if (deleted) finish();
                        }));
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        });



    }

    private void onSave() {
        // Basic required fields
        String title = titleInput.getText().toString().trim();
        String hotel = hotelInput.getText().toString().trim();
        String sStart = startInput.getText().toString().trim();
        String sEnd   = endInput.getText().toString().trim();

        if (TextUtils.isEmpty(title)) { titleInput.setError("Required"); return; }
        if (TextUtils.isEmpty(hotel)) { hotelInput.setError("Required"); return; }
        LocalDate start = parseDateOrError(sStart, startInput);
        if (start == null) return;
        LocalDate end = parseDateOrError(sEnd, endInput);
        if (end == null) return;

        // B3d: end date must be after start date
        if (!end.isAfter(start)) {
            endInput.setError("End date must be after start date");
            Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean creating = (vacationId == -1L);
        Vacation v = creating ? new Vacation() : current != null ? current : new Vacation();
        v.title = title;
        v.hotel = hotel;
        v.startDate = start;
        v.endDate   = end;

        if (creating) {
            viewModel.add(v, this::finish);
        } else {
            viewModel.update(v, this::finish);
        }
    }

    @Nullable
    private LocalDate parseDateOrError(String text, EditText field) {
        try {
            return LocalDate.parse(text); // expects YYYY-MM-DD
        } catch (DateTimeParseException ex) {
            field.setError("Use YYYY-MM-DD");
            Toast.makeText(this, "Invalid date: use YYYY-MM-DD", Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}
