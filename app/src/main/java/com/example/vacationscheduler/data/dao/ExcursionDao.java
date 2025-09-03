package com.example.vacationscheduler.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.vacationscheduler.data.entity.Excursion;
import java.util.List;

@Dao
public interface ExcursionDao {
    @Insert long insert(Excursion e);
    @Update int update(Excursion e);
    @Delete int delete(Excursion e);

    @Query("SELECT * FROM excursions WHERE vacationId = :vacationId ORDER BY date")
    LiveData<List<Excursion>> forVacation(long vacationId);
}

