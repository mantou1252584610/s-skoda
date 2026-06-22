package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.service.MobileService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝旧版SDK (2.x) 手机验证码接口测试
 */
public class MobileCodeSdkTest {

    private static MobileService mobileService;

    @BeforeClass
    public static void init() {
        mobileService = EsignSdkClient.getServiceClient().mobileService();
    }

    @Test
    public void testSendSignMobileCode() {
        String mobile = "13800138000";
        System.out.println("发送签署短信验证码: " + com.alibaba.fastjson.JSON.toJSONString(mobileService.sendSignMobileCode(mobile)));
    }

    @Test
    public void testSendSignMobileVoice() {
        String mobile = "13800138000";
        System.out.println("发送签署语音验证码: " + com.alibaba.fastjson.JSON.toJSONString(mobileService.sendSignMobileVoice(mobile)));
    }

    @Test
    public void testSendSignMobileCode3rd() {
        String mobile = "13800138000";
        String bizType = "SIGN";
        System.out.println("发送第三方签署短信验证码: " + com.alibaba.fastjson.JSON.toJSONString(mobileService.sendSignMobileCode3rd(mobile, bizType)));
    }
}
