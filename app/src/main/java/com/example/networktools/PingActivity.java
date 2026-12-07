package com.example.networktools;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Layar paling banyak materinya. Fungsinya: ping sebuah host, atau mengecek
 * apakah port TCP tertentu terbuka.
 *
 * P3: startActivityForResult (pilih host), onSaveInstanceState
 * P4: Log
 * P5: EditText + inputType, RadioButton, Spinner, CheckBox, Switch,
 *     context menu, popup menu
 */
public class PingActivity extends AppCompatActivity {

    private static final String TAG = PingActivity.class.getSimpleName();

    // Kode penanda: dipakai untuk membedakan hasil dari Activity mana yang kembali
    private static final int REQUEST_PICK_HOST = 1;

    // Kunci untuk menyimpan teks hasil ke Bundle saat layar diputar
    private static final String KEY_RESULT = "key_result";

    private TextInputLayout tilHost, tilPort;
    private EditText etHost, etPort;
    private RadioGroup rgMode;
    private Spinner spCount;
    private CheckBox cbSave;
    private MaterialSwitch swTimeout;
    private Button btnRun;
    private LinearProgressIndicator progress;
    private TextView tvResult;

    // Ping dan koneksi socket tidak boleh jalan di main thread (aplikasi akan force close
    // dengan NetworkOnMainThreadException), jadi dijalankan di thread terpisah ini.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_ping);
        UiUtils.setupToolbar(this, true);

        tilHost = findViewById(R.id.tilHost);
        tilPort = findViewById(R.id.tilPort);
        etHost = findViewById(R.id.etHost);
        etPort = findViewById(R.id.etPort);
        rgMode = findViewById(R.id.rgMode);
        spCount = findViewById(R.id.spCount);
        cbSave = findViewById(R.id.cbSave);
        swTimeout = findViewById(R.id.swTimeout);
        btnRun = findViewById(R.id.btnRun);
        progress = findViewById(R.id.progress);
        tvResult = findViewById(R.id.tvResult);
        Button btnPick = findViewById(R.id.btnPick);
        ImageButton ibMore = findViewById(R.id.ibMore);

        // Kolom port hanya relevan untuk mode "Cek port TCP", jadi di awal dimatikan
        // lalu mengikuti pilihan RadioButton.
        tilPort.setEnabled(false);
        rgMode.setOnCheckedChangeListener(
                (group, checkedId) -> tilPort.setEnabled(checkedId == R.id.rbPort));

        // Buka HostPickerActivity dan minta hasilnya kembali (lihat onActivityResult)
        btnPick.setOnClickListener(v -> startActivityForResult(
                new Intent(this, HostPickerActivity.class), REQUEST_PICK_HOST));

        btnRun.setOnClickListener(v -> jalankan());
        ibMore.setOnClickListener(this::tampilkanPopup);

        // Tombol "Done" di keyboard dibuat sama fungsinya dengan tombol Jalankan
        etPort.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                jalankan();
                return true;
            }
            return false;
        });

        // Daftarkan TextView hasil ke context menu: tekan lama untuk memunculkannya
        registerForContextMenu(tvResult);

        // Kalau Activity dibuat ulang (misal HP diputar), isi hasil sebelumnya dikembalikan
        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(KEY_RESULT);
            if (saved != null) tvResult.setText(saved);
        }
    }

    // Dipanggil sebelum Activity dihancurkan oleh perubahan konfigurasi (rotasi).
    // EditText otomatis disimpan Android karena punya id, tetapi teks hasil di
    // TextView tidak, jadi kita simpan sendiri di sini.
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_RESULT, tvResult.getText().toString());
    }

    // ---- Menerima hasil dari HostPickerActivity ----

    // startActivityForResult sudah ditandai deprecated oleh Android, tetapi masih
    // berfungsi dan sesuai dengan yang diajarkan di materi, jadi dipakai di sini.
    @SuppressWarnings("deprecation")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Cek tiga hal: hasil dari request kita, pengguna memilih (bukan menekan Back), dan ada datanya
        if (requestCode == REQUEST_PICK_HOST && resultCode == RESULT_OK && data != null) {
            String host = data.getStringExtra(HostPickerActivity.EXTRA_HOST);
            if (host != null) {
                etHost.setText(host);
                etHost.setSelection(host.length()); // kursor ke akhir teks
                Log.d(TAG, "Host dipilih: " + host);
            }
        }
    }

    // ---- Proses utama ----

    private void jalankan() {
        // Hapus pesan error dari percobaan sebelumnya
        tilHost.setError(null);
        tilPort.setError(null);

        // 1. Validasi input
        final String host = etHost.getText().toString().trim();
        if (host.isEmpty()) {
            tilHost.setError(getString(R.string.err_host_empty));
            etHost.requestFocus();
            return;
        }

        final boolean modePort = rgMode.getCheckedRadioButtonId() == R.id.rbPort;
        int portValue = 0;
        if (modePort) {
            try {
                portValue = Integer.parseInt(etPort.getText().toString().trim());
            } catch (NumberFormatException e) {
                portValue = -1; // kolom kosong atau bukan angka
            }
            if (!NetworkUtils.isValidPort(portValue)) {
                tilPort.setError(getString(R.string.err_port_invalid));
                etPort.requestFocus();
                return;
            }
        }

        // Variabel yang dipakai di dalam lambda harus final, makanya disalin ke sini
        final int port = portValue;
        final int count = Integer.parseInt(spCount.getSelectedItem().toString());
        final int timeout = swTimeout.isChecked() ? 10000 : 3000; // milidetik

        setRunning(true);
        Log.d(TAG, "Mulai " + (modePort ? "tcp " : "ping ") + host + " x" + count);

        // 2. Kerjakan di background thread
        executor.execute(() -> {
            StringBuilder sb = new StringBuilder();
            int success = 0;
            long totalMs = 0;
            sb.append("$ ").append(modePort ? "tcp " + host + ":" + port : "ping " + host).append("\n");

            try {
                // DNS lookup: ubah nama host (google.com) jadi alamat IP
                InetAddress addr = InetAddress.getByName(host);
                sb.append("Alamat: ").append(addr.getHostAddress()).append("\n\n");

                for (int i = 1; i <= count; i++) {
                    long start = SystemClock.elapsedRealtime();
                    boolean up = false;

                    if (modePort) {
                        // Cek port: coba membuka koneksi TCP. Berhasil = port terbuka.
                        try (Socket socket = new Socket()) {
                            socket.connect(new InetSocketAddress(addr, port), timeout);
                            up = true;
                        } catch (IOException e) {
                            up = false;
                        }
                    } else {
                        // isReachable() hasilnya mirip ping, tetapi cara kerjanya
                        // tergantung implementasi Android, jadi bisa berbeda dari
                        // perintah ping di terminal.
                        up = addr.isReachable(timeout);
                    }

                    long ms = SystemClock.elapsedRealtime() - start;
                    if (up) {
                        success++;
                        totalMs += ms;
                    }
                    sb.append(String.format(Locale.US, "#%d  %s  %d ms\n",
                            i, up ? "OK   " : "GAGAL", ms));
                }
            } catch (UnknownHostException e) {
                sb.append("Host tidak ditemukan.\n");
            } catch (IOException e) {
                sb.append("Error: ").append(e.getMessage()).append("\n");
            }

            String ringkas = success + "/" + count + " berhasil";
            if (success > 0) ringkas += ", rata-rata " + (totalMs / success) + " ms";
            sb.append("\n").append(ringkas);

            final String hasil = sb.toString();
            final String ringkasan = ringkas;

            // 3. Tampilan hanya boleh diubah dari main thread, makanya pakai runOnUiThread
            runOnUiThread(() -> {
                // Pengguna mungkin sudah menutup layar sebelum proses selesai
                if (isFinishing() || isDestroyed()) return;

                tvResult.setText(hasil);
                setRunning(false);

                if (cbSave.isChecked()) {
                    HistoryStore.add(new HistoryItem(
                            modePort ? HistoryItem.TYPE_PORT : HistoryItem.TYPE_PING,
                            modePort ? host + ":" + port : host,
                            ringkasan, hasil, System.currentTimeMillis()));
                }
                Log.d(TAG, "Selesai: " + ringkasan);
            });
        });
    }

    // Tampilkan progress bar dan matikan tombol selama proses berjalan,
    // supaya pengguna tidak menekan Jalankan berkali-kali.
    private void setRunning(boolean running) {
        progress.setVisibility(running ? View.VISIBLE : View.GONE);
        btnRun.setEnabled(!running);
    }

    // ---- Context menu: muncul saat teks hasil ditekan lama ----

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.context_copy) {
            aksiSalin();
        } else if (id == R.id.context_share) {
            aksiBagikan();
        } else if (id == R.id.context_clear) {
            aksiBersihkan();
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }

    // ---- Popup menu: muncul saat ikon titik tiga di samping "Hasil" ditekan ----
    // Isinya sama dengan context menu. Dibuat dua-duanya supaya kedua jenis menu
    // dari materi P5 ada contohnya. Logikanya dipakai bersama lewat aksiSalin dkk.

    private void tampilkanPopup(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor); // anchor = view tempat popup menempel
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_copy) {
                aksiSalin();
            } else if (id == R.id.popup_share) {
                aksiBagikan();
            } else if (id == R.id.popup_clear) {
                aksiBersihkan();
            } else {
                return false;
            }
            return true;
        });
        popup.show();
    }

    // Cegah menyalin atau membagikan teks petunjuk ("Hasil akan tampil di sini")
    private boolean adaHasil() {
        String text = tvResult.getText().toString();
        boolean ada = !text.isEmpty() && !text.equals(getString(R.string.hint_result));
        if (!ada) Toast.makeText(this, R.string.toast_nothing, Toast.LENGTH_SHORT).show();
        return ada;
    }

    private void aksiSalin() {
        if (adaHasil()) UiUtils.copyText(this, tvResult.getText().toString());
    }

    private void aksiBagikan() {
        if (adaHasil()) UiUtils.shareText(this, tvResult.getText().toString());
    }

    private void aksiBersihkan() {
        tvResult.setText(R.string.hint_result);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Hentikan thread background supaya tidak jalan terus setelah layar ditutup
        executor.shutdownNow();
    }
}
