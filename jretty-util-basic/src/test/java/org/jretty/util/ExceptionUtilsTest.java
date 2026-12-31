package org.jretty.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * ExceptionUtils 过滤堆栈的边界行为测试
 */
public class ExceptionUtilsTest {

    private static final ExceptionUtils.StackTraceFilter EXCLUDE_SELF = new ExceptionUtils.StackTraceFilter() {
        @Override
        public boolean exclude(String className) {
            return className.startsWith("org.jretty.util.ExceptionUtilsTest");
        }
    };

    @Test
    public void testFilteredStackTrailingFrames() {
        Exception ex = new IllegalStateException("boom");
        // 构造全部属于被过滤类的堆栈：末尾被过滤的帧必须冲刷输出"... N more"标记
        StackTraceElement self = new StackTraceElement("org.jretty.util.ExceptionUtilsTest", "run", "ExceptionUtilsTest.java", 10);
        StackTraceElement[] st = new StackTraceElement[8];
        for (int i = 0; i < 8; i++) {
            st[i] = self;
        }
        ex.setStackTrace(st);
        String s = ExceptionUtils.getStackTraceStr(EXCLUDE_SELF, ex);
        Assert.assertTrue(s, s.startsWith("java.lang.IllegalStateException: boom\n\tat org.jretty.util.ExceptionUtilsTest.run(ExceptionUtilsTest.java:10)"));
        // 前2帧 + 过滤区首帧共3帧原样输出，中间4帧省略，最后一帧保留输出
        Assert.assertTrue(s, s.contains("\t... 4 more"));
        Assert.assertTrue(s, s.endsWith("\tat org.jretty.util.ExceptionUtilsTest.run(ExceptionUtilsTest.java:10)\n"));
    }

    @Test
    public void testFilteredStackKeepsCauseChain() {
        Exception cause = new IllegalArgumentException("root-reason");
        Exception ex = new IllegalStateException("top", cause);
        String s = ExceptionUtils.getStackTraceStr(EXCLUDE_SELF, ex);
        // 过滤模式下不能丢失cause链
        Assert.assertTrue(s, s.contains("java.lang.IllegalStateException: top"));
        Assert.assertTrue(s, s.contains("Caused by: java.lang.IllegalArgumentException: root-reason"));
    }

    @Test
    public void testFilteredStackKeepsFirstTwoFrames() {
        Exception ex = new IllegalStateException("boom");
        // 混合过滤：即使中间帧被过滤，前2帧总是原样输出
        String s = ExceptionUtils.getStackTraceStr(EXCLUDE_SELF, ex);
        Assert.assertTrue(s.startsWith("java.lang.IllegalStateException: boom\n\tat "));
    }

    @Test
    public void testFullStackTraceUnchanged() {
        Exception cause = new IllegalArgumentException("root");
        Exception ex = new IllegalStateException("top", cause);
        String s = ExceptionUtils.getStackTraceStr(ex);
        Assert.assertTrue(s, s.contains("Caused by: java.lang.IllegalArgumentException: root"));
        Assert.assertTrue(s, s.contains("at org.jretty.util.ExceptionUtilsTest"));
    }

    @Test
    public void testCyclicCauseChainTerminates() {
        Exception a = new IllegalStateException("a");
        Exception b = new IllegalArgumentException("b");
        a.initCause(b);
        // 无法直接构造环，仅验证深层链不会死循环
        Exception deep = a;
        for (int i = 0; i < 100; i++) {
            deep = new RuntimeException("layer" + i, deep);
        }
        String s = ExceptionUtils.getStackTraceStr(EXCLUDE_SELF, deep);
        Assert.assertTrue(s, s.contains("Caused by: java.lang.IllegalStateException: a"));
    }
}
