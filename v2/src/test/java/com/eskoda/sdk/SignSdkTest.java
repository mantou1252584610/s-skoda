package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.PosBean;
import com.timevale.esign.sdk.tech.bean.SignParamBean;
import com.timevale.esign.sdk.tech.bean.SignPDFFileBean;
import com.timevale.esign.sdk.tech.impl.constants.SignType;
import com.timevale.esign.sdk.tech.service.SelfSignService;
import com.timevale.esign.sdk.tech.service.UserSignService;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Collections;

/**
 * e签宝旧版SDK (2.x) 签署接口测试
 */
public class SignSdkTest {

    private static SelfSignService selfSignService;
    private static UserSignService userSignService;

    @BeforeClass
    public static void init() {
        selfSignService = EsignSdkClient.getServiceClient().selfSignService();
        userSignService = EsignSdkClient.getServiceClient().userSignService();
    }

    @Test
    public void testSelfLocalSignPDF() {
        SignPDFFileBean fileBean = new SignPDFFileBean();
        fileBean.setSrcPdfFile("/path/to/pdf");

        PosBean pos = new PosBean();
        pos.setPosType(1);
        pos.setPosPage("1");
        pos.setPosX(100);
        pos.setPosY(100);

        System.out.println("自身签署PDF: " + com.alibaba.fastjson.JSON.toJSONString(selfSignService.localSignPdf(fileBean, pos, "sealId", SignType.Key)));
    }

    @Test
    public void testUserLocalSignPDF() {
        SignPDFFileBean fileBean = new SignPDFFileBean();
        fileBean.setSrcPdfFile("/path/to/pdf");

        PosBean pos = new PosBean();
        pos.setPosType(1);
        pos.setPosPage("1");
        pos.setPosX(100);
        pos.setPosY(100);

        System.out.println("用户本地签署PDF: " + com.alibaba.fastjson.JSON.toJSONString(userSignService.localSignPDF("accountId", "sealId", fileBean, pos, SignType.Key)));
    }

    @Test
    public void testUserLocalSafeSignPDF() {
        SignPDFFileBean fileBean = new SignPDFFileBean();
        fileBean.setSrcPdfFile("/path/to/pdf");

        PosBean pos = new PosBean();
        pos.setPosType(1);
        pos.setPosPage("1");
        pos.setPosX(100);
        pos.setPosY(100);

        System.out.println("用户本地安全签署PDF: " + com.alibaba.fastjson.JSON.toJSONString(userSignService.localSafeSignPDF("accountId", "sealId", fileBean, pos, SignType.Key, "13800138000")));
    }

    @Test
    public void testUserLocalSafeSignPDF3rd() {
        SignPDFFileBean fileBean = new SignPDFFileBean();
        fileBean.setSrcPdfFile("/path/to/pdf");

        PosBean pos = new PosBean();
        pos.setPosType(1);
        pos.setPosPage("1");
        pos.setPosX(100);
        pos.setPosY(100);

        System.out.println("用户本地安全签署PDF(第三方): " + com.alibaba.fastjson.JSON.toJSONString(userSignService.localSafeSignPDF3rd("accountId", "sealId", fileBean, pos, SignType.Key, "13800138000", "code")));
    }

    @Test
    public void testUserLocalSafeMultiSignPDF() {
        SignParamBean signParam = new SignParamBean();
        PosBean pos = new PosBean();
        pos.setPosType(1);
        pos.setPosPage("1");
        pos.setPosX(100);
        pos.setPosY(100);
        signParam.setSignPos(pos);

        SignPDFFileBean fileBean = new SignPDFFileBean();
        fileBean.setSrcPdfFile("/path/to/pdf");
        signParam.setFileBean(fileBean);

        System.out.println("用户本地安全批量签署PDF: " + com.alibaba.fastjson.JSON.toJSONString(userSignService.localSafeMultiSignPDF("accountId", Collections.singletonList(signParam), "sealId", "13800138000")));
    }
}
