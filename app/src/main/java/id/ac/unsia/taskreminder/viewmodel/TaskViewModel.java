/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskViewModel.java
 *  ViewModel yang menjembatani UI dengan TaskRepository. Menyediakan
 *  data aktivitas dalam bentuk LiveData sehingga tampilan otomatis
 *  ter-update setiap kali isi Room Database berubah.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import id.ac.unsia.taskreminder.data.TaskEntity;
import id.ac.unsia.taskreminder.data.TaskRepository;
import id.ac.unsia.taskreminder.util.AppConstants;
import id.ac.unsia.taskreminder.util.DateUtils;

public class TaskViewModel extends AndroidViewModel {

    /** Objek penampung kondisi pencarian & filter yang sedang aktif. */
    public static class FilterState {
        public String query = "";
        public String category = AppConstants.CATEGORY_ALL;
        public int status = AppConstants.STATUS_ALL;
        public boolean onlyToday = false;

        FilterState copy() {
            FilterState f = new FilterState();
            f.query = this.query;
            f.category = this.category;
            f.status = this.status;
            f.onlyToday = this.onlyToday;
            return f;
        }
    }

    private final TaskRepository repository;

    private final MutableLiveData<FilterState> filterState = new MutableLiveData<>();
    private final FilterState currentFilter = new FilterState();

    private final LiveData<List<TaskEntity>> filteredTasks;

    private final LiveData<Integer> totalCount;
    private final LiveData<Integer> doneCount;
    private final LiveData<Integer> pendingCount;
    private final LiveData<Integer> lateCount;
    private final LiveData<List<TaskEntity>> upcomingTasks;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);

        filterState.setValue(currentFilter.copy());

        // Setiap kali filter berubah, query Room otomatis dijalankan ulang
        filteredTasks = Transformations.switchMap(filterState, f -> {
            long from = -1L;
            long to = -1L;
            if (f.onlyToday) {
                from = DateUtils.startOfToday();
                to = DateUtils.endOfToday();
            }
            return repository.filter(f.query, f.category, f.status, from, to);
        });

        totalCount = repository.countAll();
        doneCount = repository.countDone();
        pendingCount = repository.countPending();
        lateCount = repository.countLate(System.currentTimeMillis());
        upcomingTasks = repository.getUpcoming();
    }

    /* ------------------------- GETTER LIVEDATA ------------------------- */

    public LiveData<List<TaskEntity>> getFilteredTasks() { return filteredTasks; }

    public LiveData<List<TaskEntity>> getUpcomingTasks() { return upcomingTasks; }

    public LiveData<Integer> getTotalCount() { return totalCount; }

    public LiveData<Integer> getDoneCount() { return doneCount; }

    public LiveData<Integer> getPendingCount() { return pendingCount; }

    public LiveData<Integer> getLateCount() { return lateCount; }

    public LiveData<TaskEntity> getTaskById(int id) { return repository.getById(id); }

    public FilterState getCurrentFilter() { return currentFilter; }

    /* ------------------------- PENCARIAN & FILTER ------------------------- */

    public void setQuery(String query) {
        currentFilter.query = query == null ? "" : query.trim();
        filterState.setValue(currentFilter.copy());
    }

    public void setCategory(String category) {
        currentFilter.category = category;
        filterState.setValue(currentFilter.copy());
    }

    /** status: -1 semua, 0 belum selesai, 1 selesai. */
    public void setStatus(int status) {
        currentFilter.status = status;
        currentFilter.onlyToday = false;
        filterState.setValue(currentFilter.copy());
    }

    public void setOnlyToday() {
        currentFilter.status = AppConstants.STATUS_ALL;
        currentFilter.onlyToday = true;
        filterState.setValue(currentFilter.copy());
    }

    public void resetFilter() {
        currentFilter.query = "";
        currentFilter.category = AppConstants.CATEGORY_ALL;
        currentFilter.status = AppConstants.STATUS_ALL;
        currentFilter.onlyToday = false;
        filterState.setValue(currentFilter.copy());
    }

    /* ------------------------- OPERASI CRUD ------------------------- */

    public void insert(TaskEntity task, TaskRepository.OnInsertedListener listener) {
        repository.insert(task, listener);
    }

    public void update(TaskEntity task, TaskRepository.OnDoneListener listener) {
        repository.update(task, listener);
    }

    public void updateStatus(int id, boolean done) {
        repository.updateStatus(id, done);
    }

    public void delete(TaskEntity task, TaskRepository.OnDoneListener listener) {
        repository.delete(task, listener);
    }

    public void deleteAll(TaskRepository.OnDoneListener listener) {
        repository.deleteAll(listener);
    }
}
