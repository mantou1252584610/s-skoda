package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.PosBean;
import com.timevale.esign.sdk.tech.bean.SignPDFFileBean;
import com.timevale.esign.sdk.tech.bean.SignPDFStreamBean;
import com.timevale.esign.sdk.tech.bean.SignParamBean;
import com.timevale.esign.sdk.tech.bean.result.CodeMultiSignResult;
import com.timevale.esign.sdk.tech.bean.result.FileDigestSignResult;
import com.timevale.esign.sdk.tech.impl.constants.SignType;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

/**
 * e签宝旧版SDK - 签署接口测试工具类
 *
 * 使用前请准备:
 * 1. esign-config.properties 配置正确
 * 2. 本地有测试用PDF文件
 * 3. 知道 accountId 和 sealId / sealData
 */
public class SignSdkTest {

    private EsignSdkClient client;
    private ServiceClient serviceClient;

    // ============= 请根据实际情况修改以下参数 =============
    /** 平台方/用户的 accountId */
    private static final String ACCOUNT_ID = "YOUR_ACCOUNT_ID";
    /** 印章ID(在e签宝官网创建的印章) */
    private static final int SEAL_ID = 123;
    /** 印章图片Base64字符串 */
    private static final String SEAL_DATA = "YOUR_SEAL_DATA_BASE64";
    /** 待签署PDF本地路径 */
    private static final String SRC_PDF_PATH = "/Users/mantou/test.pdf";
    /** 签署后PDF保存路径 */
    private static final String DST_PDF_PATH = "/Users/mantou/test_signed.pdf";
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
     * 平台自身PDF摘要签署（本地文件 + 印章标识）
     */
    @Test
    public void testSelfLocalSignPDFBySealId() {
        SignPDFFileBean file = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.selfSignService().localSignPdf(file, pos, SEAL_ID, SignType.Single);
        printSignResult("平台自身签署(印章ID)", result);
    }

    /**
     * 平台自身PDF摘要签署（本地文件 + 印章图片Base64）
     */
    @Test
    public void testSelfLocalSignPDFBySealData() {
        SignPDFFileBean file = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.selfSignService().localSignPdf(file, pos, SEAL_DATA, SignType.Single);
        printSignResult("平台自身签署(印章图片)", result);
    }

    /**
     * 平台自身PDF摘要签署（文件流 + 印章标识）
     */
    @Test
    public void testSelfLocalSignPDFStreamBySealId() {
        byte[] pdfBytes = readFileBytes(SRC_PDF_PATH);
        SignPDFStreamBean stream = buildSignPDFStreamBean(pdfBytes, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.selfSignService().localSignPdf(stream, pos, SEAL_ID, SignType.Single);
        printSignResult("平台自身签署流(印章ID)", result);
    }

    /**
     * 平台用户PDF摘要签署（本地文件 + 印章图片Base64）
     */
    @Test
    public void testUserLocalSignPDF() {
        SignPDFFileBean file = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSignPDF(ACCOUNT_ID, SEAL_DATA, file, pos, SignType.Single);
        printSignResult("平台用户签署", result);
    }

    /**
     * 平台用户PDF摘要签署（文件流 + 印章图片Base64）
     */
    @Test
    public void testUserLocalSignPDFStream() {
        byte[] pdfBytes = readFileBytes(SRC_PDF_PATH);
        SignPDFStreamBean stream = buildSignPDFStreamBean(pdfBytes, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSignPDF(ACCOUNT_ID, SEAL_DATA, stream, pos, SignType.Single);
        printSignResult("平台用户签署流", result);
    }

    /**
     * 平台用户PDF摘要签署 - 短信验证码方式（本地文件）
     * 需要先调用 MobileCodeSdkTest 发送验证码
     */
    @Test
    public void testUserLocalSafeSignPDF() {
        String code = "123456"; // 收到的短信验证码

        SignPDFFileBean file = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSafeSignPDF(ACCOUNT_ID, SEAL_DATA, file, pos, SignType.Single, code);
        printSignResult("平台用户安全签署", result);
    }

    /**
     * 平台用户PDF摘要签署 - 短信验证码方式（文件流）
     */
    @Test
    public void testUserLocalSafeSignPDFStream() {
        String code = "123456";

        byte[] pdfBytes = readFileBytes(SRC_PDF_PATH);
        SignPDFStreamBean stream = buildSignPDFStreamBean(pdfBytes, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSafeSignPDF(ACCOUNT_ID, SEAL_DATA, stream, pos, SignType.Single, code);
        printSignResult("平台用户安全签署流", result);
    }

    /**
     * 平台用户PDF摘要签署 - 指定手机号短信验证码方式（本地文件）
     */
    @Test
    public void testUserLocalSafeSignPDF3rd() {
        String mobile = "13800138000";
        String code = "123456";

        SignPDFFileBean file = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSafeSignPDF3rd(ACCOUNT_ID, SEAL_DATA, file, pos, SignType.Single, mobile, code);
        printSignResult("平台用户指定手机安全签署", result);
    }

    /**
     * 平台用户PDF摘要签署 - 指定手机号短信验证码方式（文件流）
     */
    @Test
    public void testUserLocalSafeSignPDF3rdStream() {
        String mobile = "13800138000";
        String code = "123456";

        byte[] pdfBytes = readFileBytes(SRC_PDF_PATH);
        SignPDFStreamBean stream = buildSignPDFStreamBean(pdfBytes, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);

        FileDigestSignResult result = serviceClient.userSignService().localSafeSignPDF3rd(ACCOUNT_ID, SEAL_DATA, stream, pos, SignType.Single, mobile, code);
        printSignResult("平台用户指定手机安全签署流", result);
    }

    /**
     * 平台用户批量签署 - 短信验证码方式
     */
    @Test
    public void testUserLocalSafeMultiSignPDF() {
        String code = "123456";

        SignParamBean param = new SignParamBean();
        SignPDFFileBean fileBean = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);
        param.setFileBean(fileBean);
        param.setSignPos(pos);
        param.setSignType(SignType.Single);

        java.util.List<SignParamBean> signParams = new java.util.ArrayList<>();
        signParams.add(param);

        CodeMultiSignResult result = serviceClient.userSignService().localSafeMultiSignPDF(ACCOUNT_ID, signParams, SEAL_DATA, code);
        System.out.println("批量签署结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getSuccessList() != null) {
            System.out.println("成功数量=" + result.getSuccessList().size());
        }
        if (result.getFailList() != null) {
            System.out.println("失败数量=" + result.getFailList().size());
        }
    }

    /**
     * 平台用户批量签署 - 指定手机号短信验证码方式
     */
    @Test
    public void testUserLocalSafeMultiSignPDF3rd() {
        String mobile = "13800138000";
        String code = "123456";

        SignParamBean param = new SignParamBean();
        SignPDFFileBean fileBean = buildSignPDFFileBean(SRC_PDF_PATH, DST_PDF_PATH, "测试文件", null);
        PosBean pos = buildXYPosBean("1", 100, 100, 159);
        param.setFileBean(fileBean);
        param.setSignPos(pos);
        param.setSignType(SignType.Single);

        java.util.List<SignParamBean> signParams = new java.util.ArrayList<>();
        signParams.add(param);

        CodeMultiSignResult result = serviceClient.userSignService().localSafeMultiSignPDF3rd(ACCOUNT_ID, signParams, SEAL_DATA, mobile, code);
        System.out.println("批量签署(指定手机)结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getSuccessList() != null) {
            System.out.println("成功数量=" + result.getSuccessList().size());
        }
        if (result.getFailList() != null) {
            System.out.println("失败数量=" + result.getFailList().size());
        }
    }

    // =================== 辅助方法 ===================

    private SignPDFFileBean buildSignPDFFileBean(String src, String dst, String fileName, String ownerPwd) {
        SignPDFFileBean bean = new SignPDFFileBean();
        bean.setSrcPdfFile(src);
        bean.setDstPdfFile(dst);
        if (fileName != null) bean.setFileName(fileName);
        if (ownerPwd != null) bean.setOwnerPassword(ownerPwd);
        return bean;
    }

    private SignPDFStreamBean buildSignPDFStreamBean(byte[] pdfBytes, String dst, String fileName, String ownerPwd) {
        SignPDFStreamBean bean = new SignPDFStreamBean();
        bean.setStream(pdfBytes);
        if (dst != null) bean.setDstPdfFile(dst);
        if (fileName != null) bean.setFileName(fileName);
        if (ownerPwd != null) bean.setOwnerPassword(ownerPwd);
        return bean;
    }

    private PosBean buildXYPosBean(String page, float x, float y, float width) {
        PosBean pos = new PosBean();
        pos.setPosType(0);
        pos.setPosPage(page);
        pos.setPosX(x);
        pos.setPosY(y);
        pos.setWidth(width);
        return pos;
    }

    private void printSignResult(String desc, FileDigestSignResult result) {
        System.out.println(desc + "结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0) {
            System.out.println("SignServiceId=" + result.getSignServiceId());
            System.out.println("DstFilePath=" + result.getDstFilePath());
        }
    }

    private byte[] readFileBytes(String path) {
        try {
            File file = new File(path);
            java.io.FileInputStream fis = new java.io.FileInputStream(file);
            byte[] buffer = new byte[(int) file.length()];
            fis.read(buffer);
            fis.close();
            return buffer;
        } catch (Exception e) {
            throw new RuntimeException("读取文件失败: " + path, e);
        }
    }
}
