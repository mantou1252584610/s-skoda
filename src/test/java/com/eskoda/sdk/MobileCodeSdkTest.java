package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.result.Result;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * e签宝旧版SDK - 签署短信验证码接口测试工具类
 */
public class MobileCodeSdkTest {

    private EsignSdkClient client;
    private ServiceClient serviceClient;

    // ============= 请根据实际情况修改以下参数 =============
    /** 接收验证码的 accountId */
    private static final String ACCOUNT_ID = "YOUR_ACCOUNT_ID";
    /** 指定接收验证码的手机号（用于sendSignMobileCode3rd） */
    private static final String MOBILE = "13800138000";
    // ===================================================

    @Before
    public void setUp() {
        client = new EsignSdkClient();
        serviceClient = client.getServiceClient();
    }

    @After
    public void tearDown() {
        client.shutdown();
    }

    /**
     * 发送签署短信验证码
     * 验证码将发送到创建账户时所填写的手机号
     */
    @Test
    public void testSendSignMobileCode() {
        Result result = serviceClient.mobileService().sendSignMobileCode(ACCOUNT_ID);
        System.out.println("发送短信验证码结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }

    /**
     * 发送签署短信语音验证码
     */
    @Test
    public void testSendSignMobileVoice() {
        Result result = serviceClient.mobileService().sendSignMobileVoice(ACCOUNT_ID);
        System.out.println("发送语音验证码结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }

    /**
     * 指定手机发送签署短信验证码
     */
    @Test
    public void testSendSignMobileCode3rd() {
        Result result = serviceClient.mobileService().sendSignMobileCode3rd(ACCOUNT_ID, MOBILE);
        System.out.println("指定手机发送验证码结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }
}
