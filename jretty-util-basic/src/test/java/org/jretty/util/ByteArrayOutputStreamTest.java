package org.jretty.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.junit.Assert;
import org.junit.Test;

public class ByteArrayOutputStreamTest {

    @Test
    public void testWriteWithLen() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] data = "0123456789abcdef".getBytes();
        int n = out.write(new ByteArrayInputStream(data), 5);
        Assert.assertEquals(5, n);
        Assert.assertEquals(5, out.size());
        Assert.assertEquals("01234", new String(out.toByteArray()));
    }

    @Test
    public void testWriteWithLenMoreThanAvailable() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] data = "01234".getBytes();
        // len大于流实际内容时，只写入流中实际可读的字节
        int n = out.write(new ByteArrayInputStream(data), 100);
        Assert.assertEquals(5, n);
        Assert.assertEquals("01234", new String(out.toByteArray()));
    }

    @Test
    public void testWriteWithLenNotExceedLen() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // 流内容多于len时，绝不能写入超过len的字节
        byte[] data = "0123456789".getBytes();
        int n = out.write(new ByteArrayInputStream(data), 3);
        Assert.assertEquals(3, n);
        Assert.assertEquals(3, out.size());
        Assert.assertEquals("012", new String(out.toByteArray()));
    }

    @Test
    public void testWriteWithLenZeroOrNegative() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] data = "0123456789".getBytes();
        Assert.assertEquals(0, out.write(new ByteArrayInputStream(data), 0));
        Assert.assertEquals(0, out.size());
        Assert.assertEquals(0, out.write(new ByteArrayInputStream(data), -1));
        Assert.assertEquals(0, out.size());
    }

    @Test
    public void testWriteWithLenAcrossBuffers() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) ('0' + (i % 10));
        }
        int n = out.write(new ByteArrayInputStream(data), 3000);
        Assert.assertEquals(3000, n);
        Assert.assertEquals(3000, out.size());
    }
}
