package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.SignBean;
import com.timevale.esign.sdk.tech.bean.SignatureBean;
import com.timevale.esign.sdk.tech.bean.result.VerifyPdfResult;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * e签宝旧版SDK - PDF验签接口测试工具类
 */
public class VerifySdkTest {

    private EsignSdkClient client;
    private ServiceClient serviceClient;

    // ============= 请根据实际情况修改以下参数 =============
    /** 已签署的PDF文件路径 */
    private static final String SIGNED_PDF_PATH = "/Users/mantou/test_signed.pdf";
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
     * PDF文档本地验签
     */
    @Test
    public void testLocalVerifyPdf() {
        VerifyPdfResult result = serviceClient.signService().localVerifyPdf(SIGNED_PDF_PATH);
        System.out.println("验签结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());

        if (result.getErrCode() == 0) {
            List<SignBean> signatures = result.getSignatures();
            System.out.println("签名数量: " + (signatures == null ? 0 : signatures.size()));
            if (signatures != null) {
                for (int i = 0; i < signatures.size(); i++) {
                    SignBean sign = signatures.get(i);
                    SignatureBean sig = sign.getSignature();
                    System.out.println("--- 签名 " + (i + 1) + " ---");
                    System.out.println("印章名称: " + sign.getSealName());
                    System.out.println("签署人: " + sign.getCert().getCn());
                    System.out.println("证书序列号: " + sign.getCert().getSn());
                    System.out.println("证书发布者: " + sign.getCert().getIssuerCN());
                    System.out.println("证书有效期: " + sign.getCert().getStartDate() + " ~ " + sign.getCert().getEndDate());
                    System.out.println("签名验证结果: " + sig.isValidate());
                    System.out.println("签署时间: " + sig.getSignDate());
                    System.out.println("时间来源: " + sig.getTimeFrom());
                }
            }
        }
    }
}
