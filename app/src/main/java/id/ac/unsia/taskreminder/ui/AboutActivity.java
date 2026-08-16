/*
 * =====================================================================
 *  APLIKASI    : Task Reminder UNSIA
 *  Name        : Adi Tri Mukti
 *  NIM         : 230401010146
 *  Kelas       : IF701
 *  Mata Kuliah : Pemrograman Bergerak - UAS Semester Genap 2025/2026
 * ---------------------------------------------------------------------
 *  AboutActivity.java  (HALAMAN 7)
 *  Menampilkan informasi aplikasi, daftar fitur, teknologi yang
 *  digunakan, serta IDENTITAS PEMBUAT aplikasi.
 * =====================================================================
 */
package id.ac.unsia.taskreminder.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import id.ac.unsia.taskreminder.BuildConfig;
import id.ac.unsia.taskreminder.databinding.ActivityAboutBinding;
import id.ac.unsia.taskreminder.util.AppConstants;

public class AboutActivity extends AppCompatActivity {

    private ActivityAboutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarAbout.setNavigationOnClickListener(v -> finish());

        binding.tvAboutVersion.setText("Versi " + AppConstants.APP_VERSION);

        binding.tvFiturList.setText(
                "•  Splash Screen dengan logo Universitas Siber Asia\n" +
                "•  Dashboard + Bottom Navigation\n" +
                "•  Data Aktivitas (tambah, ubah, hapus, tandai selesai)\n" +
                "•  Pencarian dan filter status / kategori aktivitas\n" +
                "•  Geser item untuk menghapus atau menandai selesai\n" +
                "•  Statistik & progres penyelesaian aktivitas\n" +
                "•  Prioritas aktivitas (Rendah / Sedang / Tinggi)\n" +
                "•  Pengingat otomatis pada tanggal & jam aktivitas\n" +
                "•  Halaman Pengaturan (nama pengguna & notifikasi)\n" +
                "•  Mode gelap (dark mode)\n" +
                "•  Background Task sinkronisasi data + Notifikasi");

        binding.tvTeknologiList.setText(
                "•  Bahasa Pemrograman  : Java\n" +
                "•  Antarmuka           : XML + Material Components\n" +
                "•  Penyimpanan Data    : Room Database\n" +
                "•  Penyimpanan Setelan : Shared Preferences\n" +
                "•  Background Task     : WorkManager\n" +
                "•  Pengingat           : AlarmManager + BroadcastReceiver\n" +
                "•  Arsitektur          : MVVM (ViewModel + LiveData)");

        // Identitas pembuat aplikasi (juga tersimpan pada BuildConfig)
        binding.tvDevName.setText(BuildConfig.DEV_NAME);
        binding.tvDevDetail.setText(
                "NIM             : " + BuildConfig.DEV_NIM + "\n" +
                "Kelas           : " + BuildConfig.DEV_KELAS + "\n" +
                "Program Studi   : " + AppConstants.DEVELOPER_PRODI + "\n" +
                "Mata Kuliah     : " + AppConstants.DEVELOPER_MATKUL + "\n" +
                "Universitas     : " + AppConstants.DEVELOPER_KAMPUS + "\n" +
                "Ujian           : UAS Semester Genap 2025/2026");
    }
}
