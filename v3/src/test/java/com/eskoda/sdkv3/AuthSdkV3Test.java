package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.request.AuthFlowSignUrlParam;
import com.timevale.esign.paas.tech.bean.request.OnlineCreateAuthParam;
import com.timevale.esign.paas.tech.service.AuthService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝3.0 SDK 企业授权签署接口测试
 * 注：AuthService 为3.0新增，请根据实际参数调整
 */
public class AuthSdkV3Test {

    private static AuthService authService;

    @BeforeClass
    public static void init() {
        authService = EsignSdkV3Client.getServiceClient().authService();
    }

    @Test
    public void testCreateAuth() {
        OnlineCreateAuthParam param = new OnlineCreateAuthParam();
        System.out.println("创建授权: " + com.alibaba.fastjson.JSON.toJSONString(authService.createAuth(param)));
    }

    @Test
    public void testGetAuthFlowUrl() {
        AuthFlowSignUrlParam param = new AuthFlowSignUrlParam();
        System.out.println("获取授权流程链接: " + com.alibaba.fastjson.JSON.toJSONString(authService.getAuthFlowUrl(param)));
    }

    @Test
    public void testQueryAuth() {
        String authId = "4485848783758312780";
        System.out.println("查询授权结果: " + com.alibaba.fastjson.JSON.toJSONString(authService.queryAuth(authId)));
    }

    @Test
    public void testCancelAuth() {
        String authId = "请替换为实际authId";
        System.out.println("取消授权: " + com.alibaba.fastjson.JSON.toJSONString(authService.cancel(authId)));
    }
}
