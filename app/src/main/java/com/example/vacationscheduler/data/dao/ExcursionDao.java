package com.example.vacationscheduler.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.vacationscheduler.data.entity.Excursion;

import java.util.List;

@Dao
public interface ExcursionDao {

    // List for a vacation (adjust column names if yours differ)
    @Query("SELECT * FROM excursions WHERE vacationId = :vacationId ORDER BY date")
    LiveData<List<Excursion>> forVacation(long vacationId);

    // ✅ Add the missing @Query and use the correct table name
    @Query("SELECT * FROM excursions WHERE id = :id LIMIT 1")
    LiveData<Excursion> get(long id);

    @Query("SELECT COUNT(*) FROM excursions WHERE vacationId = :vacationId")
    int countForVacation(long vacationId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Excursion e);

    @Update
    int update(Excursion e);

    @Delete
    int delete(Excursion e);
}
