package com.example.vacationscheduler.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.vacationscheduler.R;
import com.example.vacationscheduler.data.entity.Vacation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class VacationEditActivity extends AppCompatActivity {

    private EditText titleInput, hotelInput, startInput, endInput;
    private VacationViewModel viewModel;
    private long vacationId = -1L;           // -1 means creating a new one
    @Nullable private Vacation current;      // populated when editing

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_edit);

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

        findViewById(R.id.manageExcursionsBtn).setOnClickListener(v -> {
            if (vacationId == -1L) {  // creating—save first
                Toast.makeText(this, "Save the vacation first", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, ExcursionListActivity.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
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
