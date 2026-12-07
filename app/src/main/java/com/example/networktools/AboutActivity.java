package com.example.networktools;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Halaman "Tentang". Dipakai untuk mendemokan implicit intent (P3):
 * kita hanya menyebut aksinya (buka web, kirim email, bagikan), dan Android
 * yang mencarikan aplikasi yang cocok (browser, Gmail, WhatsApp, dll).
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.enableEdgeToEdge(this);
        setContentView(R.layout.activity_about);
        UiUtils.setupToolbar(this, true);

        findViewById(R.id.btnDocs).setOnClickListener(v -> bukaWeb());
        findViewById(R.id.btnEmail).setOnClickListener(v -> kirimEmail());
        findViewById(R.id.btnShareApp).setOnClickListener(
                v -> UiUtils.shareText(this, getString(R.string.share_app_text)));
    }

    // Dipanggil dari XML: android:onClick="klikLogo" di ImageView.
    // Contoh gambar yang bisa diklik (P5).
    public void klikLogo(View view) {
        Toast.makeText(this, R.string.toast_logo, Toast.LENGTH_SHORT).show();
    }

    // Implicit intent 1: ACTION_VIEW + Uri http -> dibuka di browser
    private void bukaWeb() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"));
        mulaiIntent(intent);
    }

    // Implicit intent 2: ACTION_SENDTO + "mailto:" -> hanya aplikasi email yang muncul.
    // (Alamat tujuan di bawah hanya contoh, ganti sesuai kebutuhan.)
    private void kirimEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"dosen@example.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        mulaiIntent(intent);
    }

    // Kalau tidak ada aplikasi yang bisa menangani intent, startActivity akan crash.
    // Materi menyarankan resolveActivity(), tapi sejak Android 11 itu butuh deklarasi
    // <queries> di manifest, jadi di sini lebih sederhana pakai try-catch.
    private void mulaiIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
