package com.example.networktools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/**
 * Kalkulator subnet IPv4. Perhitungannya sendiri ada di NetworkUtils;
 * class ini hanya mengurus input, tampilan, dan riwayat.
 *
 * Bisa dibuka langsung dari menu, atau dari StatusActivity dengan membawa
 * IP dan prefix lewat intent extras.
 */
public class SubnetActivity extends AppCompatActivity {

    // Kunci extra. Dibuat public static final supaya pengirim tidak salah ketik.
    public static final String EXTRA_IP = "com.example.networktools.EXTRA_IP";
    public static final String EXTRA_PREFIX = "com.example.networktools.EXTRA_PREFIX";

    private static final String KEY_RESULT = "key_result";

    private TextInputLayout tilIp;
    private EditText etIp;
    private Spinner spPrefix;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_subnet);
        UiUtils.setupToolbar(this, true);

        tilIp = findViewById(R.id.tilIp);
        etIp = findViewById(R.id.etIp);
        spPrefix = findViewById(R.id.spPrefix);
        tvResult = findViewById(R.id.tvResult);
        Button btnCalc = findViewById(R.id.btnCalc);
        Button btnShare = findViewById(R.id.btnShare);

        // Isi Spinner dimulai dari /8, jadi /24 ada di posisi ke-16 (24 - 8)
        spPrefix.setSelection(24 - 8);

        // Baca data kiriman dari Activity sebelumnya. Kalau dibuka dari menu biasa,
        // tidak ada extras: ip bernilai null dan prefix memakai nilai default 24.
        Intent intent = getIntent();
        String ip = intent.getStringExtra(EXTRA_IP);
        int prefix = intent.getIntExtra(EXTRA_PREFIX, 24);

        boolean dariIntent = ip != null && NetworkUtils.isValidIPv4(ip);
        if (dariIntent) {
            etIp.setText(ip);
            // Spinner hanya punya /8 sampai /30, jadi nilai di luar itu dipotong
            prefix = Math.max(8, Math.min(30, prefix));
            spPrefix.setSelection(prefix - 8);
        }

        btnCalc.setOnClickListener(v -> hitung());
        btnShare.setOnClickListener(v -> {
            String text = tvResult.getText().toString();
            if (text.equals(getString(R.string.hint_result))) {
                Toast.makeText(this, R.string.toast_nothing, Toast.LENGTH_SHORT).show();
            } else {
                UiUtils.shareText(this, text); // implicit intent ACTION_SEND
            }
        });

        // Pulihkan hasil setelah rotasi. Kalau bukan rotasi tapi data datang dari
        // intent, langsung hitung supaya pengguna tidak perlu menekan tombol lagi.
        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(KEY_RESULT);
            if (saved != null) tvResult.setText(saved);
        } else if (dariIntent) {
            hitung();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_RESULT, tvResult.getText().toString());
    }

    private void hitung() {
        tilIp.setError(null);

        String ip = etIp.getText().toString().trim();
        if (!NetworkUtils.isValidIPv4(ip)) {
            tilIp.setError(getString(R.string.err_ip_invalid));
            return;
        }

        // Item Spinner berbentuk "/24". Karakter "/" dibuang dulu baru jadi angka.
        int prefix = Integer.parseInt(spPrefix.getSelectedItem().toString().substring(1));

        StringBuilder sb = new StringBuilder();
        sb.append(baris("Input", ip + "/" + prefix));
        sb.append(baris("Network", NetworkUtils.getNetworkAddress(ip, prefix)));
        sb.append(baris("Subnet mask", NetworkUtils.getSubnetMask(prefix)));
        sb.append(baris("Broadcast", NetworkUtils.getBroadcastAddress(ip, prefix)));
        sb.append(baris("Host awal", NetworkUtils.getFirstHost(ip, prefix)));
        sb.append(baris("Host akhir", NetworkUtils.getLastHost(ip, prefix)));
        sb.append(baris("Jumlah host", String.valueOf(NetworkUtils.getTotalHosts(prefix))));
        sb.append(baris("Kelas IP", NetworkUtils.getIpClass(ip)));
        sb.append(baris("Tipe", NetworkUtils.isPrivateIp(ip) ? "Private" : "Public"));

        String hasil = sb.toString().trim();
        tvResult.setText(hasil);

        // Simpan ke riwayat (selalu, tidak ada checkbox seperti di Ping)
        HistoryStore.add(new HistoryItem(HistoryItem.TYPE_SUBNET, ip + "/" + prefix,
                "Network " + NetworkUtils.getNetworkAddress(ip, prefix)
                        + ", " + NetworkUtils.getTotalHosts(prefix) + " host",
                hasil, System.currentTimeMillis()));
    }

    // "%-12s" = rata kiri selebar 12 karakter, supaya tanda ":" sejajar
    // (hasilnya rapi karena tampil dengan font monospace)
    private String baris(String label, String nilai) {
        return String.format(Locale.US, "%-12s: %s\n", label, nilai);
    }
}
