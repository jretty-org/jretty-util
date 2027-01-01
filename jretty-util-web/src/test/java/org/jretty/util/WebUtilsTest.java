package org.jretty.util;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import org.junit.Assert;
import org.junit.Test;

public class WebUtilsTest {

    @Test
    public void testBuildUrlWithParams() {
        // null / empty map 原样返回
        Assert.assertEquals("http://z.cn/app", WebUtils.buildUrlWithParams("http://z.cn/app", null));
        Assert.assertEquals("http://z.cn/app",
                WebUtils.buildUrlWithParams("http://z.cn/app", new HashMap<String, Object>()));

        // url 无 '?' 用 '?' 开始拼接
        Map<String, Object> params = new TreeMap<String, Object>();
        params.put("name", "jretty");
        Assert.assertEquals("http://z.cn/app?name=jretty",
                WebUtils.buildUrlWithParams("http://z.cn/app", params));

        // url 已有 '?' 用 '&' 连接
        Assert.assertEquals("http://z.cn/app?a=1&name=jretty",
                WebUtils.buildUrlWithParams("http://z.cn/app?a=1", params));

        // 多参数之间用 '&'
        Map<String, Object> params2 = new TreeMap<String, Object>();
        params2.put("a", "1");
        params2.put("b", "2");
        String url2 = WebUtils.buildUrlWithParams("http://z.cn/app", params2);
        Assert.assertEquals("http://z.cn/app?a=1&b=2", url2);

        // value 做 URL 编码
        Map<String, Object> params3 = new HashMap<String, Object>();
        params3.put("kw", "hello world&x=1");
        Assert.assertEquals("http://z.cn/s?kw=hello+world%26x%3D1",
                WebUtils.buildUrlWithParams("http://z.cn/s", params3));

        // value 为 null 的条目被忽略
        Map<String, Object> params4 = new HashMap<String, Object>();
        params4.put("a", null);
        params4.put("b", "2");
        Assert.assertEquals("http://z.cn/app?b=2", WebUtils.buildUrlWithParams("http://z.cn/app", params4));
    }

}
