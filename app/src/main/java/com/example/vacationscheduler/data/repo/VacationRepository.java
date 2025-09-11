package com.example.vacationscheduler.data.repo;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.example.vacationscheduler.data.dao.ExcursionDao;
import com.example.vacationscheduler.data.dao.VacationDao;
import com.example.vacationscheduler.data.db.AppDatabase;
import com.example.vacationscheduler.data.entity.Vacation;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class VacationRepository {
    private final VacationDao vacationDao;
    private final ExcursionDao excursionDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    public VacationRepository(Application app) {
        AppDatabase db = AppDatabase.get(app);
        vacationDao = db.vacationDao();
        excursionDao = db.excursionDao();
    }

    public LiveData<List<Vacation>> getAll() { return vacationDao.getAll(); }
    public LiveData<Vacation> get(long id) { return vacationDao.get(id); }

    public void insert(Vacation v, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { vacationDao.insert(v); if (onDone!=null) onDone.run(); });
    }
    public void update(Vacation v, Runnable onDone) {
        Executors.newSingleThreadExecutor().execute(() -> { vacationDao.update(v); if (onDone!=null) onDone.run(); });
    }
    public interface DeleteCallback { void onResult(boolean deleted, String message); }
    public void delete(Vacation v, DeleteCallback cb) {
        executor.execute(() -> {
            int count = excursionDao.countForVacation(v.id);
            if (count > 0) {
                if (cb != null) cb.onResult(false, "Cannot delete: excursions exist for this vacation");
                return;
            }
            vacationDao.delete(v);
            if (cb != null) cb.onResult(true, null);
        });
    }
}
