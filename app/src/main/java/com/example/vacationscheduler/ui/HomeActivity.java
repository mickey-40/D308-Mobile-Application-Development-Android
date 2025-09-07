package com.example.vacationscheduler.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.vacationscheduler.R;

public class HomeActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button open = findViewById(R.id.openVacationsBtn);
        open.setOnClickListener(v ->
                startActivity(new Intent(this, VacationListActivity.class))
        );
    }
}
