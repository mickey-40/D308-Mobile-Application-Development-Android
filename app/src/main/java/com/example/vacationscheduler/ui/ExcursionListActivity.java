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
import com.example.vacationscheduler.data.entity.Excursion;

public class ExcursionListActivity extends AppCompatActivity {
    private long vacationId;
    private ExcursionViewModel vm;
    private ExcursionAdapter adapter;

    @Override public boolean onSupportNavigateUp() { onBackPressed(); return true; }


    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        vacationId = getIntent().getLongExtra("vacationId", -1L);
        if (vacationId == -1L) { finish(); return; }

        RecyclerView rv = findViewById(R.id.excursionRecycler);
        FloatingActionButton fab = findViewById(R.id.addExcursionFab);

        adapter = new ExcursionAdapter(
                e -> {
                    android.util.Log.d("EX_LIST", "click id=" + e.id + " title=" + e.title);
                    Toast.makeText(this, "Open id=" + e.id, Toast.LENGTH_SHORT).show();

                    Intent i = new Intent(this, ExcursionEditActivity.class);
                    i.putExtra("vacationId", vacationId);
                    i.putExtra("excursionId", e.id);   // must be > 0
                    startActivity(i);
                },
                e -> vm.delete(e, () -> runOnUiThread(() ->
                        Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show()))
        );


        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(ExcursionViewModel.class);
        vm.forVacation(vacationId).observe(this, list -> adapter.submit(list));

        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, ExcursionEditActivity.class);
            i.putExtra("vacationId", vacationId);
            startActivity(i);
        });
    }
}
