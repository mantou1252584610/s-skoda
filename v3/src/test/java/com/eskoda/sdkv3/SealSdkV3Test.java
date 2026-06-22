package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.enums.OrganizeTemplateType;
import com.timevale.esign.paas.tech.enums.PersonTemplateType;
import com.timevale.esign.paas.tech.enums.SealColor;
import com.timevale.esign.paas.tech.enums.StampRuleEnum;
import com.timevale.esign.paas.tech.service.TemplateSealService;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Collections;

/**
 * e签宝3.0 SDK 印章接口测试
 * 注：3.0中 SealService 已移除，改为 TemplateSealService
 */
public class SealSdkV3Test {

    private static TemplateSealService templateSealService;

    @BeforeClass
    public static void init() {
        templateSealService = EsignSdkV3Client.getServiceClient().templateSealService();
    }

    @Test
    public void testCreatePsnSeal() {
        System.out.println("创建个人印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createPsnSeal("accountId", "sealName", PersonTemplateType.RECTANGLE, SealColor.RED, StampRuleEnum.SEAL_NONE)));
    }

    @Test
    public void testCreateOrgSeal() {
        System.out.println("创建企业印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createOrgSeal("accountId", OrganizeTemplateType.STAR, "name", Collections.singletonList("code"), "text", SealColor.RED)));
    }

    @Test
    public void testCreatePersonalSeal() {
        System.out.println("创建个人模板印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createPersonalSeal("accountId", PersonTemplateType.RECTANGLE, SealColor.RED, StampRuleEnum.SEAL_NONE)));
    }

    @Test
    public void testCreateOfficialSeal() {
        System.out.println("创建公章模板印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createOfficialSeal(OrganizeTemplateType.STAR, "accountId", Collections.singletonList("code"), "text", SealColor.RED)));
    }

    @Test
    public void testCreatePersonCloudSeal() {
        System.out.println("创建个人云印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createPersonCloudSeal("accountId", PersonTemplateType.RECTANGLE, SealColor.RED, StampRuleEnum.SEAL_NONE)));
    }

    @Test
    public void testCreateOfficialCloudSeal() {
        System.out.println("创建公章云印章: " +
                com.alibaba.fastjson.JSON.toJSONString(templateSealService.createOfficialCloudSeal("accountId", OrganizeTemplateType.STAR, SealColor.RED, Collections.singletonList("code"), "text")));
    }

    @Test
    public void testSealInfoParse() {
        System.out.println("印章信息解析: " + com.alibaba.fastjson.JSON.toJSONString(templateSealService.sealInfoParse("sealId")));
    }
}
