package org.jretty.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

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

    @Test
    public void testGetFileMD5() throws IOException {
        // 与 md5Crypt 一致：文件内容即 UTF-8 字节流
        String content = "hello jretty";
        File file = File.createTempFile("jretty-md5-test", ".txt");
        file.deleteOnExit();
        FileOutputStream fos = new FileOutputStream(file);
        try {
            fos.write(content.getBytes("UTF-8"));
        } finally {
            fos.close();
        }
        Assert.assertEquals(AlgorithmUtils.md5Crypt(content), AlgorithmUtils.getFileMD5(file));
        Assert.assertEquals(AlgorithmUtils.getFileMD5(file), AlgorithmUtils.getFileMD5(file.getAbsolutePath()));

        // 空文件的已知 MD5 固定向量
        File empty = File.createTempFile("jretty-md5-empty", ".txt");
        empty.deleteOnExit();
        Assert.assertEquals("d41d8cd98f00b204e9800998ecf8427e", AlgorithmUtils.getFileMD5(empty));

        // 参数校验
        try {
            AlgorithmUtils.getFileMD5("");
            Assert.fail("empty path should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            AlgorithmUtils.getFileMD5((File) null);
            Assert.fail("null file should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            AlgorithmUtils.getFileMD5(new File(empty.getParentFile(), "no-such-file-" + System.nanoTime() + ".txt"));
            Assert.fail("missing file should throw NestedRuntimeException");
        } catch (NestedRuntimeException e) {
            // expected
        }
    }
}
