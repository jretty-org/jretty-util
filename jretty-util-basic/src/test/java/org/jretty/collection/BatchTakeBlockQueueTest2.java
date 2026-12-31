package org.jretty.util;

import org.junit.Assert;
import org.junit.Test;

public class BatchTakeBlockQueueTest2 {

    @Test
    public void testDrainToMayWaitReturnValue() throws Exception {
        BatchTakeBlockQueue<String> queue = new BatchTakeBlockQueue<String>(1024, 1);
        queue.offer("a");
        queue.offer("b");
        queue.offer("c");
        java.util.List<String> list = new java.util.ArrayList<String>();
        int n = queue.drainToMayWait(list);
        // 返回值必须是取出的元素个数，而不是-1
        Assert.assertEquals(3, n);
        Assert.assertEquals(3, list.size());
        Assert.assertTrue(list.contains("a"));
        Assert.assertTrue(list.contains("b"));
        Assert.assertTrue(list.contains("c"));
        Assert.assertEquals(0, queue.size());
    }

    @Test
    public void testDrainToMayWaitMaxElements() throws Exception {
        BatchTakeBlockQueue<String> queue = new BatchTakeBlockQueue<String>(1024, 1);
        for (int i = 0; i < 10; i++) {
            queue.offer(String.valueOf(i));
        }
        java.util.List<String> list = new java.util.ArrayList<String>();
        int n = queue.drainToMayWait(list, 1);
        // maxElements=1时只能取1条，不能再多
        Assert.assertEquals(1, n);
        Assert.assertEquals(1, list.size());
        Assert.assertEquals(9, queue.size());

        list.clear();
        n = queue.drainToMayWait(list, 3);
        Assert.assertEquals(3, n);
        Assert.assertEquals(6, queue.size());
    }

    @Test
    public void testDrainToMayWaitUnlimited() throws Exception {
        BatchTakeBlockQueue<String> queue = new BatchTakeBlockQueue<String>(1024, 1);
        for (int i = 0; i < 7; i++) {
            queue.offer(String.valueOf(i));
        }
        java.util.List<String> list = new java.util.ArrayList<String>();
        int n = queue.drainToMayWait(list);
        Assert.assertEquals(7, n);
        Assert.assertEquals(0, queue.size());
    }
}
