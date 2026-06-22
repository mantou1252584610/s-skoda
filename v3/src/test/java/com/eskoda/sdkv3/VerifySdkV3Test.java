package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.request.FilePdfParam;
import com.timevale.esign.paas.tech.service.SignVerifyService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝3.0 SDK PDF验签接口测试
 * 注：3.0中 VerifyPDFHelper 改为 SignVerifyService
 */
public class VerifySdkV3Test {

    private static SignVerifyService signVerifyService;

    @BeforeClass
    public static void init() {
        signVerifyService = EsignSdkV3Client.getServiceClient().signVerifyService();
    }

    @Test
    public void testLocalVerifyPdf() {
        FilePdfParam param = new FilePdfParam();
        param.setSrcPdfFile("/path/to/signed.pdf");
        System.out.println("本地验证PDF签名: " + com.alibaba.fastjson.JSON.toJSONString(signVerifyService.localVerifyPdf(param)));
    }
}
