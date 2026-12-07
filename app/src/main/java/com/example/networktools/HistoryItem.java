package com.example.networktools;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Model data untuk satu baris riwayat (class biasa, hanya menyimpan data).
 * Field dibuat final karena riwayat tidak diubah setelah dibuat.
 */
public class HistoryItem {

    public static final String TYPE_PING = "Ping";
    public static final String TYPE_PORT = "Port";
    public static final String TYPE_SUBNET = "Subnet";

    private final String type;
    private final String target;
    private final String summary;
    private final String detail;
    private final long timeMillis;

    public HistoryItem(String type, String target, String summary, String detail, long timeMillis) {
        this.type = type;
        this.target = target;
        this.summary = summary;
        this.detail = detail;
        this.timeMillis = timeMillis;
    }

    public String getType() { return type; }

    public String getTarget() { return target; }

    public String getSummary() { return summary; }

    public String getDetail() { return detail; }

    // Ubah milidetik menjadi teks tanggal, misal "07 Des 2026, 19:30:12"
    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss",
                Locale.forLanguageTag("id-ID"));
        return sdf.format(new Date(timeMillis));
    }
}
