package com.example.vacationscheduler.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.time.LocalDate;

@Entity(
        tableName = "excursions",
        foreignKeys = @ForeignKey(
                entity = Vacation.class,
                parentColumns = "id",
                childColumns = "vacationId",
                onDelete = ForeignKey.NO_ACTION // we will block deletion ourselves to satisfy rubric
        ),
        indices = {@Index("vacationId")}
)
public class Excursion {
    @PrimaryKey(autoGenerate = true) public long id;
    public long vacationId;
    public String title;
    public LocalDate date;
}

