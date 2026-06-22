package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Test;

/**
 * e签宝新OPEN API 个人认证接口测试
 * 注：请根据实际业务替换请求参数和接口路径
 */
public class PersonCertOpenApiTest {

    @Test
    public void testTelecomAuth() {
        String body = "{"
                + "\"name\":\"张三\","
                + "\"idCardNum\":\"110101199001011234\","
                + "\"mobile\":\"13800138000\""
                + "}";
        String res = EsignOpenApiClient.post("/v3/persons/telecom-auth", body);
        System.out.println("电信运营商三要素认证: " + res);
    }

    @Test
    public void testGetSignerCertificationUrl() {
        String accountId = "请替换为实际accountId";
        String body = "{"
                + "\"authType\":\"INDIVIDUAL\","
                + "\"contextInfo\":{"
                + "  \"notifyUrl\":\"https://example.com/notify\","
                + "  \"redirectUrl\":\"https://example.com/return\""
                + "  }"
                + "}";
        String res = EsignOpenApiClient.post("/v3/signers/" + accountId + "/certification-url", body);
        System.out.println("获取签署人认证链接: " + res);
    }
}
