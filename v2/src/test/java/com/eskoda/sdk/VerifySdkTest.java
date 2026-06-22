package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.service.SignService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝旧版SDK (2.x) PDF验签接口测试
 */
public class VerifySdkTest {

    private static SignService signService;

    @BeforeClass
    public static void init() {
        signService = EsignSdkClient.getServiceClient().signService();
    }

    @Test
    public void testLocalVerifyPdf() {
        System.out.println("本地验证PDF签名: " + com.alibaba.fastjson.JSON.toJSONString(signService.localVerifyPdf("/path/to/signed.pdf")));
    }
}
