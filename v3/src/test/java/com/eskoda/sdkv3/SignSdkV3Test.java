package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.request.OrgSignParam;
import com.timevale.esign.paas.tech.bean.request.PersonSignParam;
import com.timevale.esign.paas.tech.service.UserSignService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝3.0 SDK 签署接口测试
 * 注：3.0中 SelfSignService 已移除，签署改为 UserSignService.orgSign / personSign
 */
public class SignSdkV3Test {

    private static UserSignService userSignService;

    @BeforeClass
    public static void init() {
        userSignService = EsignSdkV3Client.getServiceClient().userSignService();
    }

    @Test
    public void testOrgSign() {
        OrgSignParam param = new OrgSignParam();
        // 请根据实际业务设置参数
        System.out.println("企业签署: " + com.alibaba.fastjson.JSON.toJSONString(userSignService.orgSign(param)));
    }

    @Test
    public void testPersonSign() {
        PersonSignParam param = new PersonSignParam();
        // 请根据实际业务设置参数
        System.out.println("个人签署: " + com.alibaba.fastjson.JSON.toJSONString(userSignService.personSign(param)));
    }
}
