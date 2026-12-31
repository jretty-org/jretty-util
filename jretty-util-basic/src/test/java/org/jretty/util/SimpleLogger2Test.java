package org.jretty.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class SimpleLogger2Test {

    private PrintStream origOut;
    private PrintStream origErr;
    private ByteArrayOutputStream outBuf;
    private ByteArrayOutputStream errBuf;

    @Before
    public void capture() throws Exception {
        origOut = System.out;
        origErr = System.err;
        outBuf = new ByteArrayOutputStream();
        errBuf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outBuf));
        System.setErr(new PrintStream(errBuf));
    }

    @After
    public void restore() {
        System.setOut(origOut);
        System.setErr(origErr);
    }

    private void invokeAdd(SimpleLogger logger, String msg, boolean isError, boolean newLine) throws Exception {
        Method add = SimpleLogger.class.getDeclaredMethod("add",
                Object.class, boolean.class, boolean.class, Throwable.class);
        add.setAccessible(true);
        add.invoke(logger, msg, isError, newLine, null);
    }

    @Test
    public void testErrorWithoutNewLineGoesToStderr() throws Exception {
        SimpleLogger logger = new SimpleLogger("");
        invokeAdd(logger, "err-no-newline", true, false);
        Assert.assertTrue(errBuf.toString().contains("err-no-newline"));
        Assert.assertFalse(outBuf.toString().contains("err-no-newline"));
    }

    @Test
    public void testInfoWithoutNewLineGoesToStdout() throws Exception {
        SimpleLogger logger = new SimpleLogger("");
        invokeAdd(logger, "info-no-newline", false, false);
        Assert.assertTrue(outBuf.toString().contains("info-no-newline"));
        Assert.assertFalse(errBuf.toString().contains("info-no-newline"));
    }

    @Test
    public void testErrorWithNewLineGoesToStderr() throws Exception {
        SimpleLogger logger = new SimpleLogger("");
        invokeAdd(logger, "err-line", true, true);
        Assert.assertTrue(errBuf.toString().contains("err-line"));
        Assert.assertFalse(outBuf.toString().contains("err-line"));
    }

    @Test
    public void testSmallLimitNoCrash() {
        // limit小于32时截断不应抛StringIndexOutOfBoundsException
        SimpleLogger logger = new SimpleLogger("");
        logger.setLimit(10);
        logger.log("0123456789abcdefghij");
        Assert.assertTrue(errBuf.size() == 0);
        Assert.assertTrue(outBuf.toString().contains("....(len="));
    }
}
