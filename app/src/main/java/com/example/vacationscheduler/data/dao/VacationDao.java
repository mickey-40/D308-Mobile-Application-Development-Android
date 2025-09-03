package com.example.vacationscheduler.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.vacationscheduler.data.entity.Vacation;
import java.util.List;

@Dao
public interface VacationDao {
    @Insert long insert(Vacation v);
    @Update int update(Vacation v);
    @Delete int delete(Vacation v);

    @Query("SELECT * FROM vacations ORDER BY startDate")
    LiveData<List<Vacation>> getAll();

    @Query("SELECT * FROM vacations WHERE id = :id LIMIT 1")
    LiveData<Vacation> get(long id);

    // helper for validation
    @Query("SELECT COUNT(*) FROM excursions WHERE vacationId = :vacationId")
    int excursionCount(long vacationId);
}

