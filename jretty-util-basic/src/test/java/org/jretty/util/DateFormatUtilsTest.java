package org.jretty.util;

import org.junit.Assert;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.jretty.tesper.LoopExecute;
import org.jretty.tesper.TestTools;

public class DateFormatUtilsTest {

    public static void main(String[] args) throws Exception {
        final Date date = new Date();
        // 效率最高，且高得多，而且线程安全
        System.out.println(DateFormatUtils.formatNowTime());
        System.out.println(DateFormatUtils.format_yyyy_MM_dd_HH_mm_ss(date));
        // 等价于上面，规避驼峰命名问题
        System.out.println(DateFormatUtils.format(date, DateFormatUtils.YYYY_MM_DD_HH_MM_SS));
    }
    
    public static void main1(String[] args) throws Exception {
        final Date date = new Date();

        // 效率最高，且高得多，而且线程安全
        System.out.println(DateFormatUtils.format_yyyy_MM_dd_HH_mm_ss(date));

        // 效率最低
        System.out.println(new SimpleDateFormat(DateFormatUtils.YYYY_MM_DD_HH_MM_SS).format(date));
        
        System.out.println(new DateFormatUtils().format(date));
        
        loopExecute(100); // 预热CPU

        loopExecute(100000); // 正式测试
    }
    
    // 循环执行
    static void loopExecute(final int times) throws Exception {
        final Date date = new Date();
        TestTools.loopExecute(new LoopExecute() {

            @Override
            public int getLoopTimes() {

                return times;
            }

            @Override
            public void execute() throws Exception {

                DateFormatUtils.format_yyyy_MM_dd_HH_mm_ss(date);
            }
        }, "DateFormatUtils-01");
        
        final SimpleDateFormat sformat = new SimpleDateFormat(DateFormatUtils.YYYY_MM_DD_HH_MM_SS);
        TestTools.loopExecute(new LoopExecute() {

            @Override
            public int getLoopTimes() {

                return times;
            }

            @Override
            public void execute() throws Exception {

                sformat.format(date);
            }
        }, "SimpleDateFormat-01");

        final DateFormatUtils format = new DateFormatUtils();
        TestTools.loopExecute(new LoopExecute() {

            @Override
            public int getLoopTimes() {

                return times;
            }

            @Override
            public void execute() throws Exception {

                format.format(date);
            }
        }, "DateFormatUtils-02");
    }


    @Test
    public void testUniqueDatePatternYearPadding() {
        // 2000~2009年份%100不足两位时必须补0，保证yyMMdd_HHmmssSSS定长16字符（无split时15字符）
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.clear();
        c.set(2005, 2, 7, 8, 9, 5);
        c.set(java.util.Calendar.MILLISECOND, 123);
        // split=false时无分隔符，共15字符
        String s = DateFormatUtils.uniqueDatePattern(c.getTimeInMillis(), false);
        Assert.assertEquals("050307080905123", s);
        // split=true时带"-"分隔符，共16字符
        s = DateFormatUtils.uniqueDatePattern(c.getTimeInMillis(), true);
        Assert.assertEquals("050307-080905123", s);

        c.clear();
        c.set(2099, 11, 31, 23, 59, 59);
        c.set(java.util.Calendar.MILLISECOND, 999);
        s = DateFormatUtils.uniqueDatePattern(c.getTimeInMillis(), true);
        Assert.assertEquals("991231-235959999", s);

        c.clear();
        c.set(2000, 0, 1, 0, 0, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        s = DateFormatUtils.uniqueDatePattern(c.getTimeInMillis(), true);
        Assert.assertEquals("000101-000000000", s);
    }
}
