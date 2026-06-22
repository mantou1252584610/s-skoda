package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.seal.OrganizeTemplateType;
import com.timevale.esign.sdk.tech.bean.seal.PersonTemplateType;
import com.timevale.esign.sdk.tech.bean.seal.SealColor;
import com.timevale.esign.sdk.tech.v3.service.TemplateSealService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝旧版SDK (2.x) 印章接口测试
 */
public class SealSdkTest {

    private static TemplateSealService templateSealService;

    @BeforeClass
    public static void init() {
        templateSealService = EsignSdkClient.getServiceClient().templateSealService();
    }

    @Test
    public void testCreatePersonalTemplateSeal() {
        System.out.println("创建个人模板印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createPersonalTemplateSeal(PersonTemplateType.RECTANGLE, "accountId", SealColor.RED)));
    }

    @Test
    public void testCreateOfficialTemplateSeal() {
        System.out.println("创建公章模板印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createOfficialTemplateSeal(OrganizeTemplateType.STAR, "accountId", "name", "code", SealColor.RED)));
    }
}
