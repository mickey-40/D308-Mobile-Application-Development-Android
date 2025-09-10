package com.example.vacationscheduler.data.repo;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.vacationscheduler.data.dao.ExcursionDao;
import com.example.vacationscheduler.data.db.AppDatabase;
import com.example.vacationscheduler.data.entity.Excursion;
import java.util.List;
import java.util.concurrent.Executors;

public class ExcursionRepository {
    private final ExcursionDao dao;
    public ExcursionRepository(Application app) { dao = AppDatabase.get(app).excursionDao(); }

    public LiveData<List<Excursion>> forVacation(long vacationId) { return dao.forVacation(vacationId); }

    public void insert(Excursion e, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { dao.insert(e); if (onDone!=null) onDone.run(); });
    }
    public void update(Excursion e, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { dao.update(e); if (onDone!=null) onDone.run(); });
    }
    public void delete(Excursion e, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { dao.delete(e); if (onDone!=null) onDone.run(); });
    }

    public LiveData<Excursion> get(long id) { return dao.get(id); }

}
