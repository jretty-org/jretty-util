package org.jretty.util;

import static org.junit.Assert.assertEquals;

import org.jretty.util.PlaceHolderParser.PRResult;
import org.junit.Assert;
import org.junit.Test;

/**
 * 多字符placeholder后缀的支持测试
 */
public class PlaceHolderParser2Test {

    private static final PlaceHolderParser.PlaceholderResolver FIXED = new PlaceHolderParser.PlaceholderResolver() {
        @Override
        public PRResult resolvePlaceholder(String placeholder) {
            return new PRResult("RESOLVED");
        }
    };

    @Test
    public void testSingleCharSuffixStillWorks() {
        PlaceHolderParser pu = new PlaceHolderParser("${", "}");
        assertEquals("aRESOLVEDb", pu.resovlePlaceHolder("a${name}b", FIXED));
        assertEquals("RESOLVED", pu.resovlePlaceHolder("${name}", FIXED));
    }

    @Test
    public void testMultiCharSuffix() {
        // 后缀为两个字符时，必须完整移除整个后缀
        PlaceHolderParser pu = new PlaceHolderParser("${", "}}");
        assertEquals("aRESOLVEDb", pu.resovlePlaceHolder("a${name}}b", FIXED));
        assertEquals("RESOLVED", pu.resovlePlaceHolder("${name}}", FIXED));
        // 无匹配后缀时原样返回
        assertEquals("a${name}b", pu.resovlePlaceHolder("a${name}b", FIXED));
    }

    @Test
    public void testMultiCharSuffixNoCrashOnUnterminated() {
        PlaceHolderParser pu = new PlaceHolderParser("${", "}}");
        // 未闭合的占位符不能抛越界异常
        assertEquals("abc${name", pu.resovlePlaceHolder("abc${name", FIXED));
        assertEquals("${x", pu.resovlePlaceHolder("${x", FIXED));
    }

    @Test
    public void testMultiCharSuffixIgnoreUnresolvable() {
        PlaceHolderParser pu = new PlaceHolderParser("${", "}}");
        PlaceHolderParser.PlaceholderResolver none = new PlaceHolderParser.PlaceholderResolver() {
            @Override
            public PRResult resolvePlaceholder(String placeholder) {
                return new PRResult(null);
            }
        };
        assertEquals("a${name}}b", pu.resovlePlaceHolder("a${name}}b", none, true));
        try {
            pu.resovlePlaceHolder("a${name}}b", none, false);
            Assert.fail("should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
        }
    }
}
