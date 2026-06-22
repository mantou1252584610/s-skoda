package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * e签宝新版OPEN API - 企业实名认证接口测试工具类
 */
public class OrgCertOpenApiTest {

    private EsignOpenApiClient client;

    @Before
    public void setUp() {
        client = new EsignOpenApiClient();
    }

    /**
     * 发起创建企业认证账户
     *
     * 参数:
     * - thirdPartyUserId: 第三方用户唯一标识
     * - creator: 创建者个人账号ID（经办人）
     * - name: 企业名称
     * - idType: 证件类型 CRED_ORG_USCC(统一社会信用代码)/CRED_ORG_REGCODE(企业工商注册号)
     * - idNumber: 证件号
     * - orgLegalName: 法定代表人姓名
     * - orgLegalIdNumber: 法定代表人身份证号
     */
    @Test
    public void testCreateOrgCertAccount() throws Exception {
        String apiPath = "/v1/organizations/createByThirdPartyUserId";

        Map<String, Object> body = new HashMap<>();
        body.put("thirdPartyUserId", "ORG_001");
        body.put("creator", "YOUR_PERSON_ACCOUNT_ID");
        body.put("name", "临沧征途汽车销售服务有限公司");
        body.put("idType", "CRED_ORG_USCC");
        body.put("idNumber", "91530900MAG06XFM4D");
        body.put("orgLegalName", "法定代表人姓名");
        body.put("orgLegalIdNumber", "310101199001011234");

        String result = client.post(apiPath, body);
        System.out.println("创建企业认证账户结果: " + result);
    }

    /**
     * 发起企业四要素认证请求
     *
     * 参数:
     * - orgAccountId: 企业账号ID
     * - agentAccountId: 经办人个人账号ID
     * - frAuthEnable: 是否开启法定代表人认证判断 true/false
     * - notifyUrl: 异步通知地址（可选）
     */
    @Test
    public void testVerifyOrgFourFactors() throws Exception {
        String orgAccountId = "YOUR_ORG_ACCOUNT_ID";
        String apiPath = "/v2/identity/auth/api/organization/enterprise/" + orgAccountId + "/fourFactors";

        Map<String, Object> body = new HashMap<>();
        body.put("agentAccountId", "YOUR_PERSON_ACCOUNT_ID");
        body.put("frAuthEnable", false);
        body.put("notifyUrl", "https://www.example.com/notify");

        String result = client.post(apiPath, body);
        System.out.println("企业四要素认证结果: " + result);
    }

    /**
     * 发起企业三要素认证请求
     *
     * 参数:
     * - orgAccountId: 企业账号ID
     * - agentAccountId: 经办人个人账号ID
     * - frAuthEnable: 是否开启法定代表人认证判断 true/false
     * - notifyUrl: 异步通知地址（可选）
     */
    @Test
    public void testVerifyOrgThreeFactors() throws Exception {
        String orgAccountId = "YOUR_ORG_ACCOUNT_ID";
        String apiPath = "/v2/identity/auth/api/organization/" + orgAccountId + "/threeFactors";

        Map<String, Object> body = new HashMap<>();
        body.put("agentAccountId", "YOUR_PERSON_ACCOUNT_ID");
        body.put("frAuthEnable", false);
        body.put("notifyUrl", "https://www.example.com/notify");

        String result = client.post(apiPath, body);
        System.out.println("企业三要素认证结果: " + result);
    }

    /**
     * 发起随机金额打款认证
     *
     * 参数:
     * - flowId: 认证流程ID
     * - cardNo: 银行卡号
     * - bank: 银行名称
     * - subbranch: 支行名称
     * - cnapsCode: 支行联行号
     * - province: 省份
     * - city: 城市
     */
    @Test
    public void testTransferRandomAmount() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/transferRandomAmount";

        Map<String, Object> body = new HashMap<>();
        body.put("cardNo", "6222021234567890123");
        body.put("bank", "中国工商银行");
        body.put("subbranch", "北京分行朝阳支行");
        body.put("cnapsCode", "102100099996");
        body.put("province", "北京市");
        body.put("city", "北京市");

        String result = client.put(apiPath, body);
        System.out.println("随机金额打款认证结果: " + result);
    }

    /**
     * 查询随机金额打款进度
     *
     * 参数:
     * - flowId: 认证流程ID
     */
    @Test
    public void testTransferProcess() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/transferProcess";

        String result = client.get(apiPath);
        System.out.println("查询打款进度结果: " + result);
    }

    /**
     * 随机金额校验
     *
     * 参数:
     * - flowId: 认证流程ID
     * - amount: 打款金额（元）
     */
    @Test
    public void testVerifyRandomAmount() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/verifyRandomAmount";

        Map<String, Object> body = new HashMap<>();
        body.put("amount", 0.12);

        String result = client.put(apiPath, body);
        System.out.println("随机金额校验结果: " + result);
    }

    /**
     * 发起模糊查询支行
     *
     * 参数:
     * - flowId: 认证流程ID（或配置的 bankQueryFlowId）
     * - keyword: 查询关键词（支行名称/联行号）
     */
    @Test
    public void testQuerySubbranch() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String keyword = "中国工商银行";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/subbranch?keyWord=" + java.net.URLEncoder.encode(keyword, "UTF-8");

        String result = client.get(apiPath);
        System.out.println("查询支行结果: " + result);
    }

    /**
     * 发起授权签署实名认证
     *
     * 参数:
     * - flowId: 认证流程ID
     * - mobileNo: 法人手机号
     * - legalRepIdNo: 法人身份证号（可选）
     * - redirectUrl: 重定向地址（可选）
     */
    @Test
    public void testLegalRepSignAuth() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/api/organization/" + flowId + "/legalRepSignAuth";

        Map<String, Object> body = new HashMap<>();
        body.put("mobileNo", "13800138000");
        body.put("legalRepIdNo", "310101199001011234");
        body.put("redirectUrl", "https://www.example.com/callback");

        String result = client.post(apiPath, body);
        System.out.println("发起授权签署实名认证结果: " + result);
    }

    /**
     * 获取授权签署链接
     *
     * 参数:
     * - flowId: 认证流程ID
     */
    @Test
    public void testSignUrl() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/signUrl";

        String result = client.get(apiPath);
        System.out.println("获取授权签署链接结果: " + result);
    }

    /**
     * 查询授权书签署状态
     *
     * 参数:
     * - flowId: 认证流程ID
     */
    @Test
    public void testLegalRepSignResult() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/organization/" + flowId + "/legalRepSignResult";

        String result = client.get(apiPath);
        System.out.println("查询授权书签署状态结果: " + result);
    }
}
