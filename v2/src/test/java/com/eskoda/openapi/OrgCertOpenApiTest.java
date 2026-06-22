package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Test;

/**
 * e签宝新OPEN API 企业认证接口测试
 * 注：请根据实际业务替换请求参数和接口路径
 */
public class OrgCertOpenApiTest {

    @Test
    public void testCreateOrgCertAccount() {
        String body = "{"
                + "\"name\":\"测试企业\","
                + "\"organCode\":\"91350100M0001XXXX1\","
                + "\"organType\":\"NORMAL\","
                + "\"legalName\":\"张三\","
                + "\"legalIdNum\":\"110101199001011234\""
                + "}";
        String res = EsignOpenApiClient.post("/v3/organizations/create-by-four-factors", body);
        System.out.println("通过四要素创建企业认证账户: " + res);
    }

    @Test
    public void testVerifyOrgFourFactors() {
        String body = "{"
                + "\"name\":\"测试企业\","
                + "\"organCode\":\"91350100M0001XXXX1\","
                + "\"legalName\":\"张三\","
                + "\"legalIdNum\":\"110101199001011234\","
                + "\"legalBankNum\":\"6222021234567890123\","
                + "\"subBranch\":\"工商银行北京分行\","
                + "\"province\":\"北京市\","
                + "\"city\":\"北京市\""
                + "}";
        String res = EsignOpenApiClient.post("/v3/organizations/verify-four-factors", body);
        System.out.println("企业四要素认证校验: " + res);
    }
}
