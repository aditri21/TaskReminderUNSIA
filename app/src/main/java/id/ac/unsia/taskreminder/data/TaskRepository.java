/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskRepository.java
 *  Perantara antara ViewModel dengan Room DAO. Seluruh operasi tulis
 *  dijalankan pada background thread menggunakan ExecutorService agar
 *  tidak memblokir UI thread.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;

public class TaskRepository {

    /** Callback sederhana untuk mengembalikan ID hasil insert. */
    public interface OnInsertedListener {
        void onInserted(int newId);
    }

    public interface OnDoneListener {
        void onDone();
    }

    private final TaskDao taskDao;

    public TaskRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.taskDao = db.taskDao();
    }

    /* ------------------------- READ ------------------------- */

    public LiveData<List<TaskEntity>> getAll() {
        return taskDao.getAll();
    }

    public LiveData<List<TaskEntity>> filter(String query, String category, int status,
                                             long fromDate, long toDate) {
        return taskDao.filter(query, category, status, fromDate, toDate);
    }

    public LiveData<TaskEntity> getById(int id) {
        return taskDao.getById(id);
    }

    public LiveData<List<TaskEntity>> getUpcoming() {
        return taskDao.getUpcoming();
    }

    public LiveData<Integer> countAll() { return taskDao.countAll(); }

    public LiveData<Integer> countDone() { return taskDao.countDone(); }

    public LiveData<Integer> countPending() { return taskDao.countPending(); }

    public LiveData<Integer> countLate(long now) { return taskDao.countLate(now); }

    /* ------------------------- WRITE ------------------------- */

    public void insert(final TaskEntity task, final OnInsertedListener listener) {
        AppDatabase.databaseExecutor.execute(() -> {
            long newId = taskDao.insert(task);
            if (listener != null) {
                listener.onInserted((int) newId);
            }
        });
    }

    public void update(final TaskEntity task, final OnDoneListener listener) {
        AppDatabase.databaseExecutor.execute(() -> {
            task.setUpdatedAt(System.currentTimeMillis());
            taskDao.update(task);
            if (listener != null) listener.onDone();
        });
    }

    public void updateStatus(final int id, final boolean done) {
        AppDatabase.databaseExecutor.execute(() ->
                taskDao.updateStatus(id, done, System.currentTimeMillis()));
    }

    public void delete(final TaskEntity task, final OnDoneListener listener) {
        AppDatabase.databaseExecutor.execute(() -> {
            taskDao.delete(task);
            if (listener != null) listener.onDone();
        });
    }

    public void deleteAll(final OnDoneListener listener) {
        AppDatabase.databaseExecutor.execute(() -> {
            taskDao.deleteAll();
            if (listener != null) listener.onDone();
        });
    }
}
