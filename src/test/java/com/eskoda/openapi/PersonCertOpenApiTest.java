package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * e签宝新版/旧版OPEN API - 个人实名认证接口测试工具类
 *
 * 包含接口:
 * 1. 个人三要素实名认证 (旧版V1 API, telecomAuth)
 * 2. 获取签章人实名认证地址 (旧版V2简易API)
 * 3. 查询签章人实名认证结果 (旧版V2简易API)
 * 4. 创建签章人实名认证账户 (旧版V2简易API)
 * 5. 更新签章人实名认证账户 (旧版V2简易API)
 * 6. 获取指定类型实名认证地址 (新版OPEN API)
 * 7. 查询人脸识别结果 (新版OPEN API)
 * 8. 查询认证信息 (新版OPEN API)
 */
public class PersonCertOpenApiTest {

    private EsignOpenApiClient client;

    @Before
    public void setUp() {
        client = new EsignOpenApiClient();
    }

    // =================== 旧版V1 API ===================

    /**
     * 个人三要素实名认证 (旧版V1 API)
     * 使用 HMACSHA256 Hex 签名
     *
     * 参数:
     * - name: 姓名
     * - idNo: 身份证号
     * - mobile: 手机号
     */
    @Test
    public void testTelecomAuth() throws Exception {
        String url = "http://itsm.tsign.cn:80/realname/rest/external/person/telecomAuth";

        Map<String, Object> body = new HashMap<>();
        body.put("name", "张三");
        body.put("idno", "310101199001011234");
        body.put("mobile", "13800138000");

        String result = client.postV1(url, body);
        System.out.println("个人三要素认证结果: " + result);
    }

    // =================== 旧版V2简易API (AppId+AppSecret) ===================

    /**
     * 获取签章人实名认证地址（个人）(旧版V2简易API)
     *
     * 参数:
     * - accountId: e签宝accountId
     * - redirectUrl: 认证完成后重定向地址
     * - notifyUrl: 异步通知地址（可选）
     * - showResultPage: 是否显示结果页 1-显示, 0-不显示
     */
    @Test
    public void testGetSignerCertificationUrl() throws Exception {
        String url = "https://o.tsign.cn/openrealname-service/url/individual";

        Map<String, Object> body = new HashMap<>();
        body.put("accountId", "YOUR_ACCOUNT_ID");
        body.put("redirectUrl", "https://www.example.com/callback");
        body.put("notifyUrl", "https://www.example.com/notify");
        body.put("showResultPage", 1);

        String result = client.postV2Simple(url, body);
        System.out.println("获取实名认证地址结果: " + result);
    }

    /**
     * 查询签章人实名认证结果（个人）(旧版V2简易API)
     *
     * 参数:
     * - accountId: e签宝accountId
     */
    @Test
    public void testGetSignerCertificationResult() throws Exception {
        String url = "https://o.tsign.cn/openrealname-service/query/psn/result";

        Map<String, Object> body = new HashMap<>();
        body.put("accountId", "YOUR_ACCOUNT_ID");

        String result = client.postV2Simple(url, body);
        System.out.println("查询实名认证结果: " + result);
    }

    /**
     * 创建签章人实名认证账户（个人）(旧版V2简易API)
     *
     * 参数:
     * - userId: 用户唯一标识
     * - name: 姓名
     * - idNo: 身份证号
     * - idType: 证件类型 1-身份证
     * - mobile: 手机号
     * - email: 邮箱（可选）
     */
    @Test
    public void testCreateSignerCertificationAccount() throws Exception {
        String url = "https://o.tsign.cn/opentreaty-service/account/create/person/v2";

        Map<String, Object> body = new HashMap<>();
        body.put("userId", "USER_001");
        body.put("name", "张三");
        body.put("idNo", "310101199001011234");
        body.put("idType", 1);
        body.put("mobile", "13800138000");
        body.put("email", "zhangsan@example.com");

        String result = client.postV2Simple(url, body);
        System.out.println("创建实名认证账户结果: " + result);
    }

    /**
     * 更新签章人实名认证账户（个人）(旧版V2简易API)
     *
     * 参数:
     * - accountId: e签宝accountId
     * - name: 姓名
     * - mobile: 手机号
     */
    @Test
    public void testUpdateSignerCertificationAccount() throws Exception {
        String url = "https://o.tsign.cn/opentreaty-service/account/person/update";

        Map<String, Object> body = new HashMap<>();
        body.put("accountId", "YOUR_ACCOUNT_ID");
        body.put("name", "张三三");
        body.put("mobile", "13800138001");

        String result = client.postV2Simple(url, body);
        System.out.println("更新实名认证账户结果: " + result);
    }

    // =================== 新版OPEN API (HMACSHA256 Base64 + ContentMD5) ===================

    /**
     * 获取签章人实名认证指定类型地址（个人）(新版OPEN API)
     *
     * 参数:
     * - accountId: e签宝accountId
     * - faceauthMode: 人脸认证方式 TENCENT(腾讯微众银行)/ZHIMACREDIT(支付宝芝麻信用)/ESIGN(e签宝刷脸)
     * - callbackUrl: 回调地址
     * - notifyUrl: 通知地址
     */
    @Test
    public void testGetSignerCertificationAssignUrl() throws Exception {
        String accountId = "YOUR_ACCOUNT_ID";
        String apiPath = "/v2/identity/auth/api/individual/" + accountId + "/face";

        Map<String, Object> body = new HashMap<>();
        body.put("faceauthMode", "ESIGN");
        body.put("callbackUrl", "https://www.example.com/callback");
        body.put("notifyUrl", "https://www.example.com/notify");

        String result = client.post(apiPath, body);
        System.out.println("获取指定类型实名认证地址结果: " + result);
    }

    /**
     * 查询人脸识别结果 (新版OPEN API)
     *
     * 参数:
     * - flowId: 实名认证流程ID
     */
    @Test
    public void testGetFaceResult() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/pub/individual/" + flowId + "/face";

        String result = client.get(apiPath);
        System.out.println("查询人脸识别结果: " + result);
    }

    /**
     * 查询认证信息 (新版OPEN API)
     *
     * 参数:
     * - flowId: 实名认证流程ID
     */
    @Test
    public void testGetCertResult() throws Exception {
        String flowId = "YOUR_FLOW_ID";
        String apiPath = "/v2/identity/auth/api/common/" + flowId + "/detail";

        String result = client.get(apiPath);
        System.out.println("查询认证信息结果: " + result);
    }
}
