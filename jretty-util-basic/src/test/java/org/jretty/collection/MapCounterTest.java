package org.jretty.collection;

import org.jretty.util.MapCounter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * 
 * @author zollty
 * @since 2018年10月10日
 */
public class MapCounterTest {
    
    @Test
    public void test() {
        MapCounter<Object> mc = new MapCounter<Object>();
        mc.add("aaa");
        mc.add("aaa");
        mc.add("bbb");
        mc.add("aaa");
        
        assertEquals(mc.getMap().get("aaa").get(), 3);
        assertEquals(mc.getMap().get("bbb").get(), 1);
        
    }


    @Test
    public void testAddReturnValue() {
        MapCounter<String> mc = new MapCounter<String>();
        // add应返回自增后的计数值：1,2,3...
        assertEquals(1, mc.add("k"));
        assertEquals(2, mc.add("k"));
        assertEquals(3, mc.add("k"));
        assertEquals(1, mc.add("other"));
        
        assertEquals(10, mc.add("d", 10));
        assertEquals(15, mc.add("d", 5));
        assertEquals(1, mc.add("e", 1));
        assertEquals(3, mc.add("e", 2));
    }
}
