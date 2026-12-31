package org.jretty.util;

import java.net.InetAddress;

import org.junit.Assert;
import org.junit.Test;

public class InetAddressHelper2Test {

    @Test
    public void testCanonicalHostNameByIp() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        InetAddressHelper helper = new InetAddressHelper(loopback).startJoin(2000);
        // getCanonicalHostName必须返回canonical name，而不是普通hostName
        String expected = loopback.getCanonicalHostName();
        Assert.assertEquals(expected, helper.getCanonicalHostName());
    }

    @Test
    public void testGetHostNameByIp() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        InetAddressHelper helper = new InetAddressHelper(loopback).startJoin(2000);
        Assert.assertNotNull(helper.getHostName());
    }

    @Test
    public void testLocalhostByName() throws Exception {
        InetAddressHelper helper = new InetAddressHelper("localhost").startJoin(2000);
        InetAddress ia = helper.getInetAddress();
        if (ia != null) {
            Assert.assertEquals(InetAddress.getByName("localhost"), ia);
        }
    }
}
