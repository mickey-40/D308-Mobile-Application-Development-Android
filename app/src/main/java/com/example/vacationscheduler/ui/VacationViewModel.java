package com.example.vacationscheduler.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.vacationscheduler.data.entity.Vacation;
import com.example.vacationscheduler.data.repo.VacationRepository;
import java.util.List;

public class VacationViewModel extends AndroidViewModel {
    private final VacationRepository repo;
    public interface DeleteCallback {
        void onResult(boolean deleted, String message);
    }

    public VacationViewModel(@NonNull Application app) {
        super(app);
        repo = new VacationRepository(app);
    }
    public LiveData<List<Vacation>> vacations() { return repo.getAll(); }
    public LiveData<Vacation> get(long id) { return repo.get(id); }

    public void add(Vacation v, Runnable done) { repo.insert(v, done); }
    public void update(Vacation v, Runnable done) { repo.update(v, done); }
    public void delete(Vacation v, VacationRepository.DeleteCallback cb) { repo.delete(v, cb); }


}
