# Task Reminder UNSIA

Aplikasi Android pencatat aktivitas harian dengan pengingat otomatis.

| | |
|---|---|
| **Name** | Adi Tri Mukti |
| **NIM** | 230401010146 |
| **Kelas** | IF701 |
| **Program Studi** | PJJ Informatika |
| **Mata Kuliah** | Pemrograman Bergerak |
| **Ujian** | UAS Semester Genap 2025/2026 |
| **Universitas** | Universitas Siber Asia (UNSIA) |

---

## 1. Cara Menjalankan

1. Ekstrak file ZIP.
2. Buka **Android Studio** → `File` → `Open…` → pilih folder **TaskReminderUNSIA**.
3. Tunggu proses **Gradle Sync** selesai (butuh koneksi internet untuk unduh dependency pertama kali).
4. Jalankan dengan tombol **Run ▶** pada emulator atau HP Android (minimal Android 7.0 / API 24).

> Jika muncul peringatan *Android SDK not found*, buka `Tools → SDK Manager` dan pastikan **Android SDK Platform 34** sudah terpasang.

---

## 2. Pemenuhan Ketentuan Soal UAS

| No | Ketentuan | Bobot | Implementasi |
|----|-----------|-------|--------------|
| 1 | Splash Screen ±3 detik | 5% | `ui/SplashActivity.java` |
| 2 | Dashboard + menu | 15% | `ui/MainActivity.java`, `ui/DashboardFragment.java` (Bottom Navigation) |
| 3 | Halaman Data Aktivitas (CRUD) | 35% | `ui/TaskListFragment.java`, `ui/AddEditTaskActivity.java` + **Room Database** |
| 4 | Halaman Pengaturan | 20% | `ui/SettingsFragment.java` + **Shared Preferences** |
| 5 | Background Task ±5 detik + ProgressBar | 15% | `worker/SyncWorker.java`, `ui/SyncActivity.java` (**WorkManager**) |
| 6 | Notification "Sinkronisasi Berhasil" | 10% | `util/NotificationHelper.java` |

---

## 3. Fitur Pengembangan (di luar ketentuan minimal)

- Pengingat otomatis per aktivitas (**AlarmManager** + `BroadcastReceiver`)
- Prioritas aktivitas (Rendah / Sedang / Tinggi) dengan penanda warna
- Pencarian aktivitas (judul & deskripsi)
- Filter status (Semua / Belum Selesai / Selesai / Hari Ini) dan filter kategori
- Tandai selesai dengan checkbox
- Geser item: ke kiri = hapus (dengan **Undo**), ke kanan = tandai selesai
- Statistik dashboard: total, selesai, tertunda, dan progress bar penyelesaian
- Agenda terdekat pada Dashboard
- Mode gelap (dark mode) tersimpan di Shared Preferences
- Penjadwalan ulang pengingat setelah HP restart (`BootReceiver`)

---

## 4. Struktur Kode

```
app/src/main/java/id/ac/unsia/taskreminder/
├── TaskReminderApp.java          Application: tema & notification channel
├── data/
│   ├── TaskEntity.java           Entity tabel "tasks"
│   ├── TaskDao.java              Query CRUD, filter, statistik
│   ├── AppDatabase.java          Room Database (Singleton)
│   └── TaskRepository.java       Perantara DAO ↔ ViewModel
├── prefs/PrefManager.java        Shared Preferences
├── viewmodel/TaskViewModel.java  ViewModel + LiveData
├── adapter/
│   ├── TaskAdapter.java          RecyclerView daftar aktivitas
│   └── AgendaAdapter.java        RecyclerView agenda dashboard
├── ui/
│   ├── SplashActivity.java
│   ├── MainActivity.java
│   ├── DashboardFragment.java
│   ├── TaskListFragment.java
│   ├── AddEditTaskActivity.java
│   ├── SettingsFragment.java
│   ├── SyncActivity.java
│   └── AboutActivity.java
├── worker/SyncWorker.java        Background task WorkManager
├── receiver/
│   ├── ReminderReceiver.java     Menampilkan notifikasi pengingat
│   └── BootReceiver.java         Jadwal ulang setelah restart
└── util/
    ├── AppConstants.java         Konstanta + identitas pembuat
    ├── DateUtils.java            Format tanggal Bahasa Indonesia
    ├── NotificationHelper.java   Channel & notifikasi
    └── ReminderScheduler.java    AlarmManager
```

---

## 5. Teknologi

Java • XML • Material Components • Room Database • Shared Preferences • WorkManager • AlarmManager • ViewModel + LiveData • RecyclerView + DiffUtil

---

*Dibuat oleh: **Adi Tri Mukti** — NIM **230401010146** — Kelas **IF701** — Universitas Siber Asia*
