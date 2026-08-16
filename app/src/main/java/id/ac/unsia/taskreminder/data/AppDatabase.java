/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  AppDatabase.java
 *  Kelas Room Database (pola Singleton) sebagai penyimpanan lokal
 *  seluruh data aktivitas aplikasi Task Reminder UNSIA.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {TaskEntity.class}, version = 1, exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {

    public static final String DB_NAME = "task_reminder_unsia.db";

    private static volatile AppDatabase INSTANCE;

    /** Executor untuk menjalankan operasi database di background thread. */
    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    public abstract TaskDao taskDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
