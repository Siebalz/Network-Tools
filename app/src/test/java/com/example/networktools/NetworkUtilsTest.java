package com.example.networktools;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Local unit test (JUnit 4) - berjalan di JVM laptop, tidak perlu HP/emulator.
 * Jalankan: klik kanan class ini > Run 'NetworkUtilsTest'.
 */
public class NetworkUtilsTest {

    @Test
    public void validIPv4_returnsTrue() {
        assertTrue(NetworkUtils.isValidIPv4("192.168.1.1"));
        assertTrue(NetworkUtils.isValidIPv4("0.0.0.0"));
        assertTrue(NetworkUtils.isValidIPv4("255.255.255.255"));
    }

    @Test
    public void invalidIPv4_returnsFalse() {
        assertFalse(NetworkUtils.isValidIPv4("256.1.1.1"));
        assertFalse(NetworkUtils.isValidIPv4("1.2.3"));
        assertFalse(NetworkUtils.isValidIPv4("a.b.c.d"));
        assertFalse(NetworkUtils.isValidIPv4("1.2.3.4.5"));
        assertFalse(NetworkUtils.isValidIPv4(""));
        assertFalse(NetworkUtils.isValidIPv4(null));
    }

    @Test
    public void port_range() {
        assertTrue(NetworkUtils.isValidPort(1));
        assertTrue(NetworkUtils.isValidPort(65535));
        assertFalse(NetworkUtils.isValidPort(0));
        assertFalse(NetworkUtils.isValidPort(65536));
    }

    @Test
    public void networkAddress_isCorrect() {
        assertEquals("192.168.1.0", NetworkUtils.getNetworkAddress("192.168.1.77", 24));
        assertEquals("10.0.0.0", NetworkUtils.getNetworkAddress("10.20.30.40", 8));
        assertEquals("192.168.1.64", NetworkUtils.getNetworkAddress("192.168.1.100", 26));
    }

    @Test
    public void broadcastAddress_isCorrect() {
        assertEquals("192.168.1.255", NetworkUtils.getBroadcastAddress("192.168.1.77", 24));
        assertEquals("192.168.1.127", NetworkUtils.getBroadcastAddress("192.168.1.100", 26));
    }

    @Test
    public void hostRange_isCorrect() {
        assertEquals("192.168.1.65", NetworkUtils.getFirstHost("192.168.1.100", 26));
        assertEquals("192.168.1.126", NetworkUtils.getLastHost("192.168.1.100", 26));
    }

    @Test
    public void subnetMask_isCorrect() {
        assertEquals("255.255.255.0", NetworkUtils.getSubnetMask(24));
        assertEquals("255.255.255.192", NetworkUtils.getSubnetMask(26));
        assertEquals("255.0.0.0", NetworkUtils.getSubnetMask(8));
    }

    @Test
    public void totalHosts_isCorrect() {
        assertEquals(254, NetworkUtils.getTotalHosts(24));
        assertEquals(62, NetworkUtils.getTotalHosts(26));
        assertEquals(2, NetworkUtils.getTotalHosts(30));
    }

    @Test
    public void ipClass_isCorrect() {
        assertEquals("A", NetworkUtils.getIpClass("10.0.0.1"));
        assertEquals("B", NetworkUtils.getIpClass("172.16.0.1"));
        assertEquals("C", NetworkUtils.getIpClass("192.168.0.1"));
    }

    @Test
    public void privateIp_detection() {
        assertTrue(NetworkUtils.isPrivateIp("10.1.2.3"));
        assertTrue(NetworkUtils.isPrivateIp("172.20.0.5"));
        assertTrue(NetworkUtils.isPrivateIp("192.168.100.1"));
        assertFalse(NetworkUtils.isPrivateIp("8.8.8.8"));
        assertFalse(NetworkUtils.isPrivateIp("172.32.0.1"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ipToLong_invalid_throws() {
        NetworkUtils.ipToLong("300.1.1.1");
    }
}
