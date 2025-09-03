package com.example.vacationscheduler.data.repo;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.vacationscheduler.data.dao.VacationDao;
import com.example.vacationscheduler.data.db.AppDatabase;
import com.example.vacationscheduler.data.entity.Vacation;
import java.util.List;
import java.util.concurrent.Executors;

public class VacationRepository {
    private final VacationDao dao;

    public VacationRepository(Application app) {
        dao = AppDatabase.get(app).vacationDao();
    }

    public LiveData<List<Vacation>> getAll() { return dao.getAll(); }
    public LiveData<Vacation> get(long id) { return dao.get(id); }

    public void insert(Vacation v, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { dao.insert(v); if (onDone!=null) onDone.run(); });
    }
    public void update(Vacation v, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { dao.update(v); if (onDone!=null) onDone.run(); });
    }
    public interface DeleteCallback { void onResult(boolean deleted, String message); }
    public void delete(Vacation v, DeleteCallback cb) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = dao.excursionCount(v.id);
            if (count > 0) {
                if (cb!=null) cb.onResult(false, "Cannot delete: excursions exist.");
            } else {
                dao.delete(v);
                if (cb!=null) cb.onResult(true, null);
            }
        });
    }
}
