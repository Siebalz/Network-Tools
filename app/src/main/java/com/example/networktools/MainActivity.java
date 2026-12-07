package com.example.networktools;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Halaman pertama yang muncul saat aplikasi dibuka (main activity).
 *
 * Materi yang dipakai di sini:
 * - P2: layout XML dan android:onClick
 * - P3: explicit intent ke Activity lain, dan callback lifecycle
 * - P4: Log.d untuk dilihat di Logcat
 * - P5: options menu, AlertDialog, FAB, tombol Back
 */
public class MainActivity extends AppCompatActivity {

    // Tag untuk filter di Logcat. Pakai nama class supaya gampang dicari.
    private static final String TAG = MainActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Dua baris di bawah ini cuma pengaturan tampilan (layar penuh + toolbar),
        // isinya ada di UiUtils.
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_main); // pasang layout XML ke Activity ini
        UiUtils.setupToolbar(this, false);      // false = halaman utama, tidak perlu tombol Up

        Log.d(TAG, "onCreate");

        // Ambil FAB dari layout lalu pasang listener klik.
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> tampilkanStatusCepat());

        // Default tombol Back langsung menutup aplikasi.
        // Callback ini mencegat Back supaya muncul dialog konfirmasi dulu.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                tampilkanDialogKeluar();
            }
        });
    }

    // Method di bawah dipanggil dari XML lewat android:onClick="bukaStatus" dst.
    // Syaratnya: public, void, dan menerima parameter View.
    // Intent(this, X.class) = explicit intent, karena kita sebut langsung Activity tujuannya.

    public void bukaStatus(View view) {
        startActivity(new Intent(this, StatusActivity.class));
    }

    public void bukaPing(View view) {
        startActivity(new Intent(this, PingActivity.class));
    }

    public void bukaSubnet(View view) {
        startActivity(new Intent(this, SubnetActivity.class));
    }

    public void bukaRiwayat(View view) {
        startActivity(new Intent(this, HistoryActivity.class));
    }

    // ---- Options menu (titik tiga di pojok kanan atas) ----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // "Inflate" = ubah file menu_main.xml jadi item menu sungguhan
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        // Pakai if-else, bukan switch, karena id dari R.id tidak lagi dianggap
        // konstanta di Android Studio versi baru sehingga switch-case error.
        if (id == R.id.action_history) {
            bukaRiwayat(null);
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_exit) {
            tampilkanDialogKeluar();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---- Dialog ----

    // Dipanggil saat FAB ditekan: ringkasan koneksi dalam bentuk dialog.
    private void tampilkanStatusCepat() {
        NetworkHelper.NetInfo info = NetworkHelper.getInfo(this);

        String pesan = getString(R.string.label_type) + ": " + info.type
                + "\n" + getString(R.string.label_internet) + ": "
                + getString(info.internet ? R.string.yes : R.string.no)
                + "\n" + getString(R.string.label_ip) + ": " + info.ipWithPrefix();

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_quick_title)
                .setMessage(pesan)
                .setPositiveButton(R.string.dialog_ok, null)   // null = cuma menutup dialog
                .setNeutralButton(R.string.dialog_detail, (dialog, which) -> bukaStatus(null))
                .show();

        Log.d(TAG, "Status cepat: " + info.type + ", " + info.ipWithPrefix());
    }

    private void tampilkanDialogKeluar() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_exit_title)
                .setMessage(R.string.dialog_exit_message)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    // ---- Lifecycle ----
    // Semua callback sengaja diberi Log supaya urutannya terlihat di Logcat.
    // Cara coba: buka Logcat, filter "MainActivity", lalu pindah layar, tekan Home,
    // atau putar HP. Perhatikan urutan pemanggilannya.

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");      // Activity mulai terlihat
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");    // kembali dari kondisi stop, misal setelah menekan Home
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");     // sudah tampil dan bisa disentuh
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");      // sebagian tertutup, misal ada dialog atau Activity lain di depan
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");       // sudah tidak terlihat
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");    // dihancurkan: ditutup, atau layar diputar
    }
}
