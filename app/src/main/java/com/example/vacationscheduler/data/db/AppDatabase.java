package com.example.vacationscheduler.data.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.vacationscheduler.data.dao.ExcursionDao;
import com.example.vacationscheduler.data.dao.VacationDao;
import com.example.vacationscheduler.data.entity.Excursion;
import com.example.vacationscheduler.data.entity.Vacation;

@Database(entities = {Vacation.class, Excursion.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();

    private static volatile AppDatabase INSTANCE;
    public static AppDatabase get(Context ctx) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(ctx.getApplicationContext(),
                                    AppDatabase.class, "vacations.db")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

