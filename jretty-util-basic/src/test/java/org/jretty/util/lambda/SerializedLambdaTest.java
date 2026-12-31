package org.jretty.util.lambda;

import org.jretty.util.Fn;
import org.jretty.util.LambdaUtils;
import org.junit.Assert;
import org.junit.Test;

/**
 * 验证影子SerializedLambda反序列化路径可用（serialVersionUID必须与java.lang.invoke.SerializedLambda一致）
 */
public class SerializedLambdaTest {

    @Test
    public void testShadowExtract() {
        // 直接走序列化提取路径，等价于LambdaUtils.extract的第三步回退路径
        SerializedLambda lambda = SerializedLambda.extract((Fn<User, String>) User::getUserName);
        Assert.assertEquals("getUserName", lambda.getImplMethodName());

        lambda = SerializedLambda.extract((Fn<User, Integer>) User::getAge);
        Assert.assertEquals("getAge", lambda.getImplMethodName());
    }

    @Test
    public void testShadowExtractInstantiatedClass() {
        SerializedLambda lambda = SerializedLambda.extract((Fn<User, String>) User::getUserName);
        String instantiatedMethodType = lambda.getInstantiatedMethodType();
        Assert.assertNotNull(instantiatedMethodType);
        Assert.assertTrue(instantiatedMethodType, instantiatedMethodType.contains("org/jretty/util/lambda/User"));
    }

    @Test
    public void testLambdaUtilsExtract() {
        LambdaMeta lm = LambdaUtils.extract((Fn<User, String>) User::getUserName);
        Assert.assertEquals("getUserName", lm.getImplMethodName());
        Assert.assertEquals(User.class, lm.getInstantiatedClass());
    }
}
