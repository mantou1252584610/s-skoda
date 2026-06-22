package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Test;

/**
 * e签宝新OPEN API 签署流程接口测试
 * 注：请根据实际业务替换请求参数和接口路径
 */
public class SignFlowOpenApiTest {

    @Test
    public void testCreateSignAuth() {
        String body = "{"
                + "\"accountId\":\"请替换为实际accountId\","
                + "\"authType\":\"SIGN_AUTH\""
                + "}";
        String res = EsignOpenApiClient.post("/v3/sign-auth", body);
        System.out.println("创建签署授权: " + res);
    }

    @Test
    public void testQueryWillAuthResult() {
        String authId = "请替换为实际authId";
        String res = EsignOpenApiClient.get("/v3/sign-auth/" + authId);
        System.out.println("查询意愿认证结果: " + res);
    }
}
