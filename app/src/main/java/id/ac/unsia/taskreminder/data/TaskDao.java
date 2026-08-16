/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskDao.java
 *  Data Access Object (DAO) berisi seluruh perintah SQL untuk operasi
 *  CRUD (Create, Read, Update, Delete) pada tabel "tasks".
 * =====================================================================
 */
package id.ac.unsia.taskreminder.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    /* ------------------------- CREATE ------------------------- */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TaskEntity task);

    /* ------------------------- UPDATE ------------------------- */
    @Update
    void update(TaskEntity task);

    @Query("UPDATE tasks SET done = :done, updatedAt = :now WHERE id = :id")
    void updateStatus(int id, boolean done, long now);

    /* ------------------------- DELETE ------------------------- */
    @Delete
    void delete(TaskEntity task);

    @Query("DELETE FROM tasks WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM tasks")
    void deleteAll();

    /* ------------------------- READ ------------------------- */

    /** Menampilkan seluruh aktivitas (belum selesai tampil lebih dulu). */
    @Query("SELECT * FROM tasks ORDER BY done ASC, dateTime ASC")
    LiveData<List<TaskEntity>> getAll();

    /**
     * Query gabungan untuk fitur PENCARIAN + FILTER.
     * - query    : kata kunci judul/deskripsi ("" berarti tanpa pencarian)
     * - category : nama kategori ("Semua" berarti semua kategori)
     * - status   : -1 semua, 0 belum selesai, 1 selesai
     * - fromDate : -1 berarti tanpa batas tanggal
     */
    @Query("SELECT * FROM tasks WHERE " +
            "(:query = '' OR title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') " +
            "AND (:category = 'Semua' OR category = :category) " +
            "AND (:status = -1 OR done = :status) " +
            "AND (:fromDate = -1 OR (dateTime BETWEEN :fromDate AND :toDate)) " +
            "ORDER BY done ASC, dateTime ASC, priority DESC")
    LiveData<List<TaskEntity>> filter(String query, String category, int status,
                                      long fromDate, long toDate);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    LiveData<TaskEntity> getById(int id);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    TaskEntity getByIdSync(int id);

    /** Agenda terdekat untuk ditampilkan pada Dashboard. */
    @Query("SELECT * FROM tasks WHERE done = 0 ORDER BY dateTime ASC LIMIT 3")
    LiveData<List<TaskEntity>> getUpcoming();

    /* ------------------------- STATISTIK DASHBOARD ------------------------- */
    @Query("SELECT COUNT(*) FROM tasks")
    LiveData<Integer> countAll();

    @Query("SELECT COUNT(*) FROM tasks WHERE done = 1")
    LiveData<Integer> countDone();

    @Query("SELECT COUNT(*) FROM tasks WHERE done = 0")
    LiveData<Integer> countPending();

    @Query("SELECT COUNT(*) FROM tasks WHERE done = 0 AND dateTime < :now")
    LiveData<Integer> countLate(long now);

    /* ------------------------- DIPAKAI BACKGROUND TASK ------------------------- */
    @Query("SELECT COUNT(*) FROM tasks")
    int countAllSync();

    @Query("SELECT * FROM tasks WHERE reminderOn = 1 AND done = 0")
    List<TaskEntity> getActiveRemindersSync();

    @Query("UPDATE tasks SET updatedAt = :now")
    void touchAll(long now);
}
