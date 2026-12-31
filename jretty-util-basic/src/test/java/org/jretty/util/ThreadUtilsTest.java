package org.jretty.util;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Assert;
import org.junit.Test;

public class ThreadUtilsTest {

    @Test
    public void testSleepThreadRestoresInterruptFlag() throws Exception {
        final AtomicBoolean interruptedAfter = new AtomicBoolean(false);
        final AtomicBoolean finished = new AtomicBoolean(false);
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Assert.fail("unexpected interrupt before sleepThread");
                }
                ThreadUtils.sleepThread(10000L);
                // sleepThread被中断后必须恢复中断标志
                interruptedAfter.set(Thread.currentThread().isInterrupted());
                finished.set(true);
            }
        });
        t.start();
        Thread.sleep(200);
        t.interrupt();
        t.join(2000);
        Assert.assertTrue(finished.get());
        Assert.assertTrue(interruptedAfter.get());
        Assert.assertFalse(t.isAlive());
    }

    @Test
    public void testSleepThreadNormalReturn() {
        long start = System.currentTimeMillis();
        ThreadUtils.sleepThread(50L);
        Assert.assertTrue(System.currentTimeMillis() - start >= 45);
    }
}
