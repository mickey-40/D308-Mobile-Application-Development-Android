package com.example.vacationscheduler.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.vacationscheduler.data.entity.Excursion;
import com.example.vacationscheduler.data.repo.ExcursionRepository;
import java.util.List;

public class ExcursionViewModel extends AndroidViewModel {
    private final ExcursionRepository repo;
    public ExcursionViewModel(@NonNull Application app){ super(app); repo = new ExcursionRepository(app); }

    public LiveData<List<Excursion>> forVacation(long vacationId){ return repo.forVacation(vacationId); }

    public LiveData<Excursion> get(long id){ return repo.get(id); }

    public void add(Excursion e, Runnable done){ repo.insert(e, done); }
    public void update(Excursion e, Runnable done){ repo.update(e, done); }
    public void delete(Excursion e, Runnable done){ repo.delete(e, done); }
}
