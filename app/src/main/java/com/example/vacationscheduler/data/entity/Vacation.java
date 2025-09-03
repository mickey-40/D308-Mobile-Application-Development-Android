package com.example.vacationscheduler.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.time.LocalDate;

@Entity(tableName = "vacations")
public class Vacation {
    @PrimaryKey(autoGenerate = true) public long id;
    public String title;
    public String hotel;
    public LocalDate startDate;
    public LocalDate endDate;
}


