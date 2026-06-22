package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.request.PlatformSignParam;
import com.timevale.esign.paas.tech.service.PlatformSignService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝3.0 SDK 平台签署接口测试
 * 注：PlatformSignService 替代了旧版的 SelfSignService
 */
public class PlatformSignSdkV3Test {

    private static PlatformSignService platformSignService;

    @BeforeClass
    public static void init() {
        platformSignService = EsignSdkV3Client.getServiceClient().platformSignService();
    }

    @Test
    public void testPlatformSign() {
        PlatformSignParam param = new PlatformSignParam();
        // 请根据实际业务设置参数
        System.out.println("平台自动签署: " + com.alibaba.fastjson.JSON.toJSONString(platformSignService.platformSign(param)));
    }
}
