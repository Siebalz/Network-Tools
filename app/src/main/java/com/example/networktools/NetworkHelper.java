package com.example.networktools;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;

import java.net.Inet4Address;
import java.net.InetAddress;

/**
 * Membaca info koneksi yang sedang aktif dari sistem Android
 * lewat ConnectivityManager. Butuh izin ACCESS_NETWORK_STATE di manifest.
 */
public final class NetworkHelper {

    private NetworkHelper() {
    }

    // Wadah hasil bacaan. Field-nya diberi nilai awal "-" supaya kalau data tidak
    // ada (misal tidak ada koneksi), layar tetap menampilkan sesuatu yang rapi.
    public static class NetInfo {
        public boolean connected = false;
        public boolean internet = false;
        public String type;
        public String ip = "-";
        public int prefix = -1;
        public String gateway = "-";
        public String dns = "-";
        public String iface = "-";

        // Contoh hasil: "192.168.1.10/24"
        public String ipWithPrefix() {
            return prefix > 0 && !"-".equals(ip) ? ip + "/" + prefix : ip;
        }
    }

    public static NetInfo getInfo(Context context) {
        NetInfo info = new NetInfo();
        info.type = context.getString(R.string.status_disconnected);

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return info;

        // getActiveNetwork() bernilai null kalau tidak ada koneksi sama sekali
        Network network = cm.getActiveNetwork();
        if (network == null) return info;

        info.connected = true;
        info.type = "Lainnya";

        // NetworkCapabilities: jenis koneksi dan apakah internetnya benar-benar bisa diakses
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps != null) {
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                info.type = "WiFi";
            } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                info.type = "Seluler";
            } else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                info.type = "Ethernet";
            }
            // VALIDATED = Android sudah mencoba dan internetnya memang bisa dipakai.
            // Bedanya dengan "terhubung ke WiFi": WiFi bisa tersambung tapi tanpa internet.
            info.internet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        }

        // LinkProperties: detail level IP (alamat, gateway, DNS)
        LinkProperties lp = cm.getLinkProperties(network);
        if (lp != null) {
            if (lp.getInterfaceName() != null) {
                info.iface = lp.getInterfaceName(); // contoh: wlan0
            }

            // Ambil alamat IPv4 pertama beserta panjang prefix-nya (/24 dll).
            // IPv6 dilewati karena kalkulator subnet hanya untuk IPv4.
            for (LinkAddress la : lp.getLinkAddresses()) {
                if (la.getAddress() instanceof Inet4Address) {
                    info.ip = la.getAddress().getHostAddress();
                    info.prefix = la.getPrefixLength();
                    break;
                }
            }

            // Gateway = tujuan dari default route (rute 0.0.0.0/0)
            for (RouteInfo route : lp.getRoutes()) {
                if (route.isDefaultRoute() && route.getGateway() instanceof Inet4Address) {
                    info.gateway = route.getGateway().getHostAddress();
                    break;
                }
            }

            // Bisa ada lebih dari satu DNS, ditulis satu per baris
            StringBuilder dns = new StringBuilder();
            for (InetAddress d : lp.getDnsServers()) {
                if (dns.length() > 0) dns.append("\n");
                dns.append(d.getHostAddress());
            }
            if (dns.length() > 0) info.dns = dns.toString();
        }
        return info;
    }
}
