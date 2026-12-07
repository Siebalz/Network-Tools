package com.example.networktools;

/**
 * Semua perhitungan jaringan ada di sini.
 *
 * Sengaja hanya memakai Java biasa (tidak ada import android.*), karena
 * dengan begitu bisa diuji dengan local unit test JUnit di laptop tanpa HP
 * (lihat NetworkUtilsTest, materi P4).
 *
 * Ide dasarnya: alamat IPv4 itu angka 32 bit. Kita ubah ke bentuk angka (long),
 * lalu pakai operasi bit untuk menghitung network, broadcast, dan lainnya.
 */
public final class NetworkUtils {

    private NetworkUtils() {
    }

    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    // IPv4 valid: 4 bagian, tiap bagian angka 0-255, dipisah titik.
    // Dicek manual (bukan hanya Integer.parseInt) supaya input seperti "1.2.3."
    // atau "+1.2.3.4" ditolak.
    public static boolean isValidIPv4(String ip) {
        if (ip == null) return false;
        String[] parts = ip.split("\\.", -1);
        if (parts.length != 4) return false;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) return false;
            for (int i = 0; i < part.length(); i++) {
                if (!Character.isDigit(part.charAt(i))) return false;
            }
            int value = Integer.parseInt(part);
            if (value < 0 || value > 255) return false;
        }
        return true;
    }

    // "192.168.1.10" -> 3232235786. Tiap bagian digeser 8 bit ke kiri lalu digabung.
    public static long ipToLong(String ip) {
        if (!isValidIPv4(ip)) {
            throw new IllegalArgumentException("IPv4 tidak valid: " + ip);
        }
        String[] p = ip.split("\\.");
        long result = 0;
        for (String s : p) {
            result = (result << 8) | Integer.parseInt(s);
        }
        return result;
    }

    public static String longToIp(long value) {
        return ((value >> 24) & 0xFF) + "." + ((value >> 16) & 0xFF) + "."
                + ((value >> 8) & 0xFF) + "." + (value & 0xFF);
    }

    // Prefix /24 artinya 24 bit pertama bernilai 1: 11111111.11111111.11111111.00000000.
    // Dipakai long (bukan int) supaya tidak jadi bilangan negatif di Java.
    private static long maskOf(int prefix) {
        if (prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("Prefix harus 0-32");
        }
        return prefix == 0 ? 0L : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
    }

    public static String getSubnetMask(int prefix) {
        return longToIp(maskOf(prefix));
    }

    // Network address = IP AND subnet mask
    public static String getNetworkAddress(String ip, int prefix) {
        return longToIp(ipToLong(ip) & maskOf(prefix));
    }

    // Broadcast = network address dengan seluruh bit host diubah jadi 1
    public static String getBroadcastAddress(String ip, int prefix) {
        long mask = maskOf(prefix);
        long network = ipToLong(ip) & mask;
        return longToIp(network | (~mask & 0xFFFFFFFFL));
    }

    // Host pertama = network + 1 (alamat network sendiri tidak bisa dipakai host).
    // Pengecualian /31 dan /32 yang tidak punya alamat network dan broadcast terpisah.
    public static String getFirstHost(String ip, int prefix) {
        long mask = maskOf(prefix);
        long network = ipToLong(ip) & mask;
        return longToIp(prefix >= 31 ? network : network + 1);
    }

    public static String getLastHost(String ip, int prefix) {
        long mask = maskOf(prefix);
        long broadcast = (ipToLong(ip) & mask) | (~mask & 0xFFFFFFFFL);
        return longToIp(prefix >= 31 ? broadcast : broadcast - 1);
    }

    // Rumus: 2^(32 - prefix) - 2. Dikurangi 2 karena alamat network dan broadcast
    // tidak bisa dipakai host. /31 (RFC 3021) dan /32 ditangani khusus.
    public static long getTotalHosts(int prefix) {
        if (prefix == 32) return 1;
        if (prefix == 31) return 2;
        return (1L << (32 - prefix)) - 2;
    }

    // Kelas ditentukan dari oktet pertama: 0-127 A, 128-191 B, 192-223 C, dst.
    public static String getIpClass(String ip) {
        int first = (int) (ipToLong(ip) >> 24);
        if (first < 128) return "A";
        if (first < 192) return "B";
        if (first < 224) return "C";
        if (first < 240) return "D (multicast)";
        return "E (reserved)";
    }

    // Rentang private (RFC 1918): 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16
    public static boolean isPrivateIp(String ip) {
        long v = ipToLong(ip);
        int a = (int) (v >> 24) & 0xFF;
        int b = (int) (v >> 16) & 0xFF;
        return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
    }
}
