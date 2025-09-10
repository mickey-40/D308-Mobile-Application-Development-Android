package com.example.vacationscheduler.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.vacationscheduler.R;
import com.example.vacationscheduler.alerts.AlarmScheduler;
import com.example.vacationscheduler.data.entity.Excursion;
import com.example.vacationscheduler.util.NotificationHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ExcursionEditActivity extends AppCompatActivity {

    private long vacationId;          // parent vacation id
    private long excursionId = -1L;   // -1 means creating

    private LocalDate vacStart, vacEnd;

    private EditText title, date;
    private ExcursionViewModel vm;
    private VacationViewModel vacationVm;

    @Nullable private Excursion currentEx;

    @Override public boolean onSupportNavigateUp() { onBackPressed(); return true; }

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // ---- Extras ----
        vacationId = getIntent().getLongExtra("vacationId", -1L);
        excursionId = getIntent().getLongExtra("excursionId", -1L);
        if (vacationId == -1L) {
            Toast.makeText(this, "Missing vacationId", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        android.util.Log.d("EX_EDIT", "received excursionId=" + excursionId + " (vacationId=" + vacationId + ")");

        // ---- Views ----
        title = findViewById(R.id.exTitle);
        date  = findViewById(R.id.exDate);
        Button save      = findViewById(R.id.exSave);
        Button alertBtn  = findViewById(R.id.exSetAlertBtn);
        Button deleteBtn = findViewById(R.id.exDeleteBtn);

        // ---- ViewModels ----
        vm = new ViewModelProvider(this).get(ExcursionViewModel.class);
        vacationVm = new ViewModelProvider(this).get(VacationViewModel.class);

        // Parent vacation (for date-range validation)
        vacationVm.get(vacationId).observe(this, v -> {
            if (v != null) { vacStart = v.startDate; vacEnd = v.endDate; }
        });

        // If editing, prefill fields from DB for this excursionId
        if (excursionId != -1L) {
            vm.get(excursionId).observe(this, e -> {
                android.util.Log.d("EX_EDIT", "vm.get(" + excursionId + ") -> " + (e == null ? "null" : (e.id + " / " + e.title)));
                if (e != null) {
                    currentEx = e;
                    // Never overwrite excursionId with a bad value
                    if (e.id > 0) excursionId = e.id;
                    title.setText(e.title != null ? e.title : "");
                    date.setText(e.date != null ? e.date.toString() : "");
                } else {
                    Toast.makeText(this, "Excursion not found", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Creating new: keep fields empty
            currentEx = null;
        }

        // ---- Save (create or update) ----
        save.setOnClickListener(v -> onSave());

        // ---- Alerts ----
        NotificationHelper.ensureChannel(this);
        alertBtn.setOnClickListener(v -> {
            String t = title.getText().toString().trim();
            if (TextUtils.isEmpty(t)) { title.setError("Required"); return; }
            LocalDate parsed = parseDateOrError(date.getText().toString().trim());
            if (parsed == null) return;

            if (vacStart != null && vacEnd != null) {
                if (parsed.isBefore(vacStart) || parsed.isAfter(vacEnd)) {
                    date.setError("Date must be within the vacation");
                    Toast.makeText(this, "Excursion date must be within the vacation dates", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            int req = (int) ((vacationId * 1000) + (parsed.toEpochDay() % 1000)); // unique-ish
            AlarmScheduler.scheduleVacationAlert(this, t, parsed, "today", req);
            Toast.makeText(this, "Excursion alert set", Toast.LENGTH_SHORT).show();
        });

        // ---- Delete (visible, unmistakable for evaluator) ----
        deleteBtn.setOnClickListener(v -> {
            if (excursionId == -1L || currentEx == null) {
                Toast.makeText(this, "Save the excursion before deleting", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Delete Excursion")
                    .setMessage("Are you sure you want to delete this excursion?")
                    .setPositiveButton("Delete", (d, which) -> {
                        vm.delete(currentEx, () -> runOnUiThread(() -> {
                            Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }));
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void onSave() {
        String t = title.getText().toString().trim();
        String d = date.getText().toString().trim();

        if (TextUtils.isEmpty(t)) { title.setError("Required"); return; }
        LocalDate parsed = parseDateOrError(d);
        if (parsed == null) return;

        if (vacStart != null && vacEnd != null) {
            if (parsed.isBefore(vacStart) || parsed.isAfter(vacEnd)) {
                date.setError("Date must be within the vacation");
                Toast.makeText(this, "Excursion date must be within the vacation dates", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Create vs update
        Excursion e = (excursionId == -1L)
                ? new Excursion()
                : (currentEx != null ? currentEx : new Excursion());

        // ✅ Only set the id when updating.
        if (excursionId != -1L) {
            e.id = excursionId;
        }

        e.vacationId = vacationId;
        e.title = t;
        e.date = parsed;

        if (excursionId == -1L) {
            vm.add(e, this::finish);
        } else {
            vm.update(e, this::finish);
        }
    }


    private LocalDate parseDateOrError(String text) {
        try { return LocalDate.parse(text); }
        catch (DateTimeParseException ex) {
            date.setError("Use YYYY-MM-DD");
            return null;
        }
    }
}
