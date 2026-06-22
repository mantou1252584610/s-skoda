package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.result.AddSealResult;
import com.timevale.esign.sdk.tech.bean.seal.OrganizeTemplateType;
import com.timevale.esign.sdk.tech.bean.seal.PersonTemplateType;
import com.timevale.esign.sdk.tech.bean.seal.SealColor;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * e签宝旧版SDK - 印章接口测试工具类
 */
public class SealSdkTest {

    private EsignSdkClient client;
    private ServiceClient serviceClient;

    // ============= 请根据实际情况修改以下参数 =============
    /** 个人/企业 accountId */
    private static final String ACCOUNT_ID = "YOUR_ACCOUNT_ID";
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
     * 创建个人模板印章（服务端）
     * PersonTemplateType 可选值:
     * - RECTANGLE: 矩形印章
     * - SQUARE: 正方形印章
     * - OVAL: 椭圆印章
     * - BORDERLESS: 无框圆形印章（纯体）
     */
    @Test
    public void testAddPersonTemplateSeal() {
        AddSealResult result = serviceClient.sealService().addTemplateSeal(
                ACCOUNT_ID, PersonTemplateType.RECTANGLE, SealColor.RED);
        printSealResult("创建个人模板印章", result);
    }

    /**
     * 创建企业模板印章（服务端）
     * OrganizeTemplateType 可选值:
     * - STAR: 五角星印章
     * - OVAL: 椭圆印章
     * hText: 横向文字（如 合同专用章）
     * qText: 下弦文字（如 12345678）
     */
    @Test
    public void testAddOrganizeTemplateSeal() {
        String hText = "合同专用章";
        String qText = "12345678";

        AddSealResult result = serviceClient.sealService().addTemplateSeal(
                ACCOUNT_ID, OrganizeTemplateType.STAR, SealColor.RED, hText, qText);
        printSealResult("创建企业模板印章", result);
    }

    /**
     * 本地创建个人模板印章
     * text: 印章上的文字
     */
    @Test
    public void testCreatePersonalTemplateSeal() {
        String text = "张三";

        AddSealResult result = serviceClient.templateSealService().createPersonalTemplateSeal(
                PersonTemplateType.RECTANGLE, text, SealColor.RED);
        printSealResult("本地创建个人模板印章", result);
    }

    /**
     * 本地创建企业模板印章
     * roundText: 印章圆环文字
     * hText: 横向文字
     * qText: 下弦文字
     */
    @Test
    public void testCreateOfficialTemplateSeal() {
        String roundText = "临沧征途汽车销售服务有限公司";
        String hText = "合同专用章";
        String qText = "12345678";

        AddSealResult result = serviceClient.templateSealService().createOfficialTemplateSeal(
                OrganizeTemplateType.STAR, roundText, hText, qText, SealColor.RED);
        printSealResult("本地创建企业模板印章", result);
    }

    private void printSealResult(String desc, AddSealResult result) {
        System.out.println(desc + "结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0) {
            System.out.println("sealData=" + result.getSealData());
        }
    }
}
