package com.example.vacationscheduler.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.vacationscheduler.R;
import com.example.vacationscheduler.data.entity.Excursion;
import com.example.vacationscheduler.data.entity.Vacation;
import com.example.vacationscheduler.alerts.AlarmScheduler;
import com.example.vacationscheduler.util.NotificationHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ExcursionEditActivity extends AppCompatActivity {
    private long vacationId;                 // parent
    private long excursionId = -1L;          // for future edit path (not needed if you only create/delete)
    private LocalDate vacStart, vacEnd;

    private EditText title, date;
    private ExcursionViewModel vm;
    private VacationViewModel vacationVm;

    @Override public boolean onSupportNavigateUp() { onBackPressed(); return true; }

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_edit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        title = findViewById(R.id.exTitle);
        date  = findViewById(R.id.exDate);
        Button save = findViewById(R.id.exSave);

        vacationId = getIntent().getLongExtra("vacationId", -1L);
        if (vacationId == -1L) { finish(); return; }

        vm = new ViewModelProvider(this).get(ExcursionViewModel.class);
        vacationVm = new ViewModelProvider(this).get(VacationViewModel.class);

        // fetch parent vacation to validate date range
        vacationVm.get(vacationId).observe(this, v -> {
            if (v != null) { vacStart = v.startDate; vacEnd = v.endDate; }
        });

        save.setOnClickListener(v -> onSave());

        NotificationHelper.ensureChannel(this);

        findViewById(R.id.exSetAlertBtn).setOnClickListener(v -> {
            // Need a date and a saved parent vacation (you already have vacationId)
            String t = title.getText().toString().trim();
            if (TextUtils.isEmpty(t)) { title.setError("Required"); return; }
            LocalDate parsed = parseDateOrError(date.getText().toString().trim());
            if (parsed == null) return;

            // Validate within vacation range (you already do this in onSave; repeat for button)
            if (vacStart != null && vacEnd != null) {
                if (parsed.isBefore(vacStart) || parsed.isAfter(vacEnd)) {
                    date.setError("Date must be within the vacation");
                    Toast.makeText(this, "Excursion date must be within the vacation dates", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Unique request code (base on vacation + day hash to avoid collisions)
            int req = (int)((vacationId * 1000) + (parsed.toEpochDay() % 1000));
            AlarmScheduler.scheduleVacationAlert(this, t, parsed, "today", req);
            Toast.makeText(this, "Excursion alert set", Toast.LENGTH_SHORT).show();
        });

    }

    private void onSave() {
        String t = title.getText().toString().trim();
        String d = date.getText().toString().trim();
        if (TextUtils.isEmpty(t)) { title.setError("Required"); return; }
        LocalDate parsed = parseDateOrError(d);
        if (parsed == null) return;

        // Validate within vacation range (B5e/B3e analogue for excursions)
        if (vacStart != null && vacEnd != null) {
            if (parsed.isBefore(vacStart) || parsed.isAfter(vacEnd)) {
                date.setError("Date must be within the vacation");
                Toast.makeText(this, "Excursion date must be within the vacation dates", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Excursion e = new Excursion();
        e.id = excursionId;
        e.vacationId = vacationId;
        e.title = t;
        e.date = parsed;

        if (excursionId == -1L) vm.add(e, this::finish); else vm.update(e, this::finish);
    }

    private LocalDate parseDateOrError(String text){
        try { return LocalDate.parse(text); }
        catch (DateTimeParseException ex){ date.setError("Use YYYY-MM-DD"); return null; }
    }
}
