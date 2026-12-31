package org.jretty.util;

import org.junit.Assert;
import org.junit.Test;

public class JrettyCacheTest {

    @Test
    public void testExpireZeroMeansPermanent() throws Exception {
        JrettyCache cache = new JrettyCache(16);
        // expire<=0 表示永久存活，不应立即过期
        Assert.assertTrue(cache.putIfAbsent("k1", "v1", 0));
        Assert.assertEquals("v1", cache.getData("k1"));
        Assert.assertTrue(cache.putIfAbsent("k2", "v2", -1));
        Assert.assertEquals("v2", cache.getData("k2"));

        Thread.sleep(50);
        Assert.assertEquals("v1", cache.getData("k1"));
        Assert.assertEquals("v2", cache.getData("k2"));
        Assert.assertEquals(2, cache.size());
    }

    @Test
    public void testPositiveExpireExpires() throws Exception {
        JrettyCache cache = new JrettyCache(16);
        Assert.assertTrue(cache.putIfAbsent("k", "v", 80));
        Assert.assertEquals("v", cache.getData("k"));
        Thread.sleep(150);
        Assert.assertNull(cache.getData("k"));
    }

    @Test
    public void testDefaultExpireTime() throws Exception {
        JrettyCache cache = new JrettyCache(1000L);
        Assert.assertTrue(cache.putIfAbsent("k", "v"));
        Assert.assertEquals("v", cache.getData("k"));
        Thread.sleep(1200);
        Assert.assertNull(cache.getData("k"));
    }

    @Test
    public void testPutIfAbsentDuplicatedKey() {
        JrettyCache cache = new JrettyCache(16);
        Assert.assertTrue(cache.putIfAbsent("k", "v1"));
        Assert.assertFalse(cache.putIfAbsent("k", "v2"));
        Assert.assertEquals("v1", cache.getData("k"));
    }
}
