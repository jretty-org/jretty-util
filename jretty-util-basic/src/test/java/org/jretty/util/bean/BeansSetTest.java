package org.jretty.util.bean;

import org.junit.Assert;
import org.junit.Test;

public class BeansSetTest {

    @Test
    public void testAddAfterRemoveNoIdCollision() {
        BeansSet bs = new BeansSet();
        bs.add("0", "first");
        bs.add("1", "second");
        bs.remove("0");
        Assert.assertEquals(1, bs.size());
        // 移除一个元素后继续add，自增id不能与已有id冲突覆盖（旧实现用size()生成id会覆盖"second"）
        bs.add("third");
        Assert.assertEquals(2, bs.size());
        Assert.assertEquals("second", bs.get("1"));
        Assert.assertEquals("third", bs.get("0"));
    }

    @Test
    public void testSeqNotResetByClear() {
        BeansSet bs = new BeansSet();
        bs.add("a");
        bs.add("b");
        bs.clear();
        bs.add("c");
        // clear后seq不回退，避免与可能残留的外部引用冲突
        Assert.assertEquals("c", bs.get("2"));
        Assert.assertEquals(1, bs.size());
    }

    @Test
    public void testGetByIndex() {
        BeansSet bs = new BeansSet();
        bs.add("x");
        bs.add("y");
        Assert.assertEquals("x", bs.<String>get(0));
        Assert.assertEquals("y", bs.<String>get(1));
        Assert.assertNull(bs.get(2));
    }

    @Test
    public void testObjectBeanTypeNullSafe() {
        ObjectBean<String> ob = new ObjectBean<String>("id", null);
        // bean为null时getType()不应NPE
        Assert.assertNull(ob.getType());
        ob.setType(String.class);
        Assert.assertEquals(String.class, ob.getType());
    }

    @Test
    public void testMixedExplicitAndAutoIds() {
        BeansSet bs = new BeansSet();
        bs.add("0", "first");
        // 自动id需跳过已存在的key，不能覆盖显式id的元素
        bs.add("second");
        Assert.assertEquals(2, bs.size());
        Assert.assertEquals("first", bs.get("0"));
        Assert.assertEquals("second", bs.get("1"));
    }
}
