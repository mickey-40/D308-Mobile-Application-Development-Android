package com.example.vacationscheduler.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.vacationscheduler.R;
import com.example.vacationscheduler.data.entity.Vacation;
import com.example.vacationscheduler.data.repo.VacationRepository;

public class VacationListActivity extends AppCompatActivity {

    private VacationViewModel viewModel;
    private VacationAdapter adapter;

    @Override public boolean onSupportNavigateUp() { onBackPressed(); return true; }


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        RecyclerView rv = findViewById(R.id.vacationRecyclerView);
        FloatingActionButton fab = findViewById(R.id.addVacationFab);

        // Adapter: click = edit, long-click = delete
        adapter = new VacationAdapter(
                v -> openEditor(v.id),
                v -> viewModel.delete(v, (deleted, msg) -> runOnUiThread(() -> {
                    Toast.makeText(this, deleted ? "Vacation deleted" : msg, Toast.LENGTH_SHORT).show();
                }))
        );


        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(VacationViewModel.class);
        viewModel.vacations().observe(this, vacations -> {
            if (vacations != null) adapter.submit(vacations);
        });

        fab.setOnClickListener(v -> openEditor(-1)); // -1 means "create new"
    }

    private void openEditor(long vacationId) {
        Intent i = new Intent(this, VacationEditActivity.class);
        i.putExtra("vacationId", vacationId);
        startActivity(i);
    }
}
