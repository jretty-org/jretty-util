package org.jretty.util;

import org.junit.Assert;
import org.junit.Test;

public class AlgorithmUtilsTest {

    @Test
    public void testShortMsgProperties() {
        String s1 = AlgorithmUtils.shortMsg("hello-world");
        Assert.assertNotNull(s1);
        Assert.assertEquals(6, s1.length());
        String validChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        for (char c : s1.toCharArray()) {
            Assert.assertTrue("char not valid: " + c, validChars.indexOf(c) >= 0);
        }
        // 相同输入必须得到相同结果
        Assert.assertEquals(s1, AlgorithmUtils.shortMsg("hello-world"));
        Assert.assertNotEquals(s1, AlgorithmUtils.shortMsg("hello-world2"));
        // 掩码必须是0x3FFFFFFF（32位），固定向量防止再退回0x0FFFFFFF（28位）
        Assert.assertEquals("7jmEjq", AlgorithmUtils.shortMsg("hello-world"));
        Assert.assertEquals("B3uYna", AlgorithmUtils.shortMsg("jretty"));
    }
}
