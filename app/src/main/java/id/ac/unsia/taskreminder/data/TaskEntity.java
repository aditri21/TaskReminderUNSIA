/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  TaskEntity.java
 *  Entity Room Database yang merepresentasikan satu baris data aktivitas
 *  pada tabel "tasks".
 * =====================================================================
 */
package id.ac.unsia.taskreminder.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "tasks")
public class TaskEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    /** Judul aktivitas (wajib diisi) */
    @ColumnInfo(name = "title")
    private String title;

    /** Deskripsi / catatan aktivitas */
    @ColumnInfo(name = "description")
    private String description;

    /** Tanggal & jam pelaksanaan aktivitas dalam bentuk millis */
    @ColumnInfo(name = "dateTime")
    private long dateTime;

    /** Kategori aktivitas: Kuliah, Tugas, Pekerjaan, Pribadi, Lainnya */
    @ColumnInfo(name = "category")
    private String category;

    /** Prioritas: 0 = Rendah, 1 = Sedang, 2 = Tinggi */
    @ColumnInfo(name = "priority")
    private int priority;

    /** Status penyelesaian aktivitas */
    @ColumnInfo(name = "done")
    private boolean done;

    /** Apakah aktivitas ini memakai pengingat (AlarmManager) */
    @ColumnInfo(name = "reminderOn")
    private boolean reminderOn;

    @ColumnInfo(name = "createdAt")
    private long createdAt;

    @ColumnInfo(name = "updatedAt")
    private long updatedAt;

    public TaskEntity() {
        this.title = "";
        this.description = "";
        this.category = "Kuliah";
        this.priority = 1;
        this.dateTime = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.reminderOn = true;
    }

    /* ------------------------- GETTER & SETTER ------------------------- */

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title == null ? "" : title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String description) { this.description = description; }

    public long getDateTime() { return dateTime; }
    public void setDateTime(long dateTime) { this.dateTime = dateTime; }

    public String getCategory() { return category == null ? "Lainnya" : category; }
    public void setCategory(String category) { this.category = category; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    public boolean isReminderOn() { return reminderOn; }
    public void setReminderOn(boolean reminderOn) { this.reminderOn = reminderOn; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    /* ------------------------- HELPER ------------------------- */

    /** Aktivitas dianggap terlambat bila belum selesai dan waktunya sudah lewat. */
    public boolean isLate() {
        return !done && dateTime < System.currentTimeMillis();
    }

    /** Label teks prioritas untuk ditampilkan pada UI. */
    @NonNull
    public String getPriorityLabel() {
        switch (priority) {
            case 2: return "Tinggi";
            case 0: return "Rendah";
            default: return "Sedang";
        }
    }
}
