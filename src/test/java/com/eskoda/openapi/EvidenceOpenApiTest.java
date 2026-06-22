package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * e签宝 场景式存证 接口测试
 *
 * 接口路径和签名方式来自 skoda 项目 SceneConfig / EvidenceServiceImpl / SceneServiceImpl 中的实际使用。
 * 签名方式：X-timevale-project-id + HMACSHA256 Hex
 *
 * 完整流程：
 * 1. 定义所属行业类型 -> 获取 businessTempletId
 * 2. 定义业务凭证 -> 获取 sceneTempletId
 * 3. 定义证据点名称 -> 获取 segmentTempletId
 * 4. 定义证据点字段属性
 * 5. 构建证据链 -> 获取 cevid（C开头）
 * 6. 创建原文存证（高级版）证据点 -> 获取 hevid（H开头）+ fileUploadUrl
 * 7. 上传待存证文档（PUT）
 * 8. 关联证据点到证据链
 * 9. 场景式存证编号关联到指定用户
 * 10. 申请数据存证证明
 * 11. 查询数据存证出证记录
 * 12. 获取存证证明查看页面URL
 * 13. 获取文件上传地址（独立接口）
 */
public class EvidenceOpenApiTest {

    private EsignOpenApiClient client;

    // ============= 请根据实际情况修改以下参数 =============
    /** 存证 projectId */
    private static final String PROJECT_ID = "请替换为存证projectId";
    /** 存证 projectSecret */
    private static final String PROJECT_SECRET = "请替换为存证projectSecret";
    /** 存证 API Host（沙箱: https://smlopenapi.esign.cn, 正式: https://openapi.esign.cn） */
    private static final String API_HOST = "https://smlopenapi.esign.cn";
    /** 出证/上传 Host */
    private static final String ISSUE_REPORT_HOST = "https://smlopenapi.esign.cn";
    /** 存证证明查看页面 Host */
    private static final String VIEW_PAGE_HOST = "https://smlopenapi.esign.cn";
    /** 待存证的本地文件路径 */
    private static final String FILE_PATH = "/path/to/contract.pdf";

    // 上一步获取的 ID（按流程逐步替换）
    private static final String BUSINESS_TEMPLET_ID = "请替换为businessTempletId";
    private static final String SCENE_TEMPLET_ID = "请替换为sceneTempletId";
    private static final String SEGMENT_TEMPLET_ID = "请替换为segmentTempletId";
    private static final String CEVID = "请替换为C开头证据链编号";
    private static final String H_EVID = "请替换为H开头证据点编号";
    private static final String FILE_UPLOAD_URL = "请替换为创建原文存证返回的url";
    private static final String SIGN_SERVICE_ID = "请替换为SignServiceId";
    private static final String REPORT_ID = "请替换为reportId";
    // ===================================================

    // 接口路径（来自 SceneConfig）
    private static final String BUS_ADD_API = "/evi-service/evidence/v1/sp/temp/bus/add";
    private static final String SCENE_ADD_API = "/evi-service/evidence/v1/sp/temp/scene/add";
    private static final String SEG_ADD_API = "/evi-service/evidence/v1/sp/temp/seg/add";
    private static final String SEG_PROP_API = "/evi-service/evidence/v1/sp/temp/seg-prop/add";
    private static final String VOUCHER_API = "/evi-service/evidence/v1/sp/scene/voucher";
    private static final String ORIGINAL_ADV_API = "/evi-service/evidence/v1/sp/segment/original-adv/url";
    private static final String VOUCHER_APPEND_API = "/evi-service/evidence/v1/sp/scene/append";
    private static final String RELATE_API = "/evi-service/evidence/v1/sp/scene/relate";
    private static final String APPLY_ISSUE_REPORT_URL = "/v1/bridge/issueReport/apply";
    private static final String QUERY_ISSUE_REPORT_URL = "/v1/bridge/issueReport/query";
    private static final String GET_UPLOAD_URL = "/v1/files/getUploadUrl";
    private static final String VIEW_PAGE_URL = "/evi-web/static/certificate-info.html";

    @Before
    public void setUp() {
        client = new EsignOpenApiClient();
    }

    // =================== 1. 定义所属行业类型 ===================

    /**
     * 定义所属行业类型
     * 接口: POST /evi-service/evidence/v1/sp/temp/bus/add
     * 返回: result.id = businessTempletId
     */
    @Test
    public void testCreateIndustryType() throws Exception {
        List<String> names = new ArrayList<>();
        names.add("汽车销售");

        Map<String, Object> param = new HashMap<>();
        param.put("name", names);

        String result = client.evidencePost(API_HOST, BUS_ADD_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("定义所属行业类型结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 2. 定义业务凭证 ===================

    /**
     * 定义业务凭证（名称）
     * 接口: POST /evi-service/evidence/v1/sp/temp/scene/add
     * 返回: result.id = sceneTempletId
     */
    @Test
    public void testCreateSceneType() throws Exception {
        List<String> names = new ArrayList<>();
        names.add("购车合同签署");

        Map<String, Object> param = new HashMap<>();
        param.put("businessTempletId", BUSINESS_TEMPLET_ID);
        param.put("name", names);

        String result = client.evidencePost(API_HOST, SCENE_ADD_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("定义业务凭证结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 3. 定义证据点名称 ===================

    /**
     * 定义业务凭证中某一证据点名称
     * 接口: POST /evi-service/evidence/v1/sp/temp/seg/add
     * 返回: result.id = segmentTempletId
     */
    @Test
    public void testCreateSegmentType() throws Exception {
        List<String> names = new ArrayList<>();
        names.add("合同签署人信息");

        Map<String, Object> param = new HashMap<>();
        param.put("sceneTempletId", SCENE_TEMPLET_ID);
        param.put("name", names);

        String result = client.evidencePost(API_HOST, SEG_ADD_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("定义证据点名称结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 4. 定义证据点字段属性 ===================

    /**
     * 定义业务凭证中某一证据点的字段属性
     * 接口: POST /evi-service/evidence/v1/sp/temp/seg-prop/add
     */
    @Test
    public void testCreateSegProp() throws Exception {
        List<Map<String, String>> properties = new ArrayList<>();

        Map<String, String> prop1 = new HashMap<>();
        prop1.put("name", "公司名称");
        prop1.put("key", "CompanyName_0");
        properties.add(prop1);

        Map<String, String> prop2 = new HashMap<>();
        prop2.put("name", "统一社会信用代码");
        prop2.put("key", "CompanySocialCreditCode_0");
        properties.add(prop2);

        Map<String, String> prop3 = new HashMap<>();
        prop3.put("name", "公司签章人手机号");
        prop3.put("key", "CompanySealKeeperMobile_0");
        properties.add(prop3);

        Map<String, Object> param = new HashMap<>();
        param.put("segmentTempletId", SEGMENT_TEMPLET_ID);
        param.put("properties", properties);

        String result = client.evidencePost(API_HOST, SEG_PROP_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("定义证据点字段属性结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 5. 构建证据链 ===================

    /**
     * 构建证据链
     * 接口: POST /evi-service/evidence/v1/sp/scene/voucher
     * 返回: evid（C开头）
     */
    @Test
    public void testCreateChainOfEvidence() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put("sceneName", "购车合同签署");
        param.put("sceneTemplateId", SCENE_TEMPLET_ID);
        param.put("linkIds", null);

        String result = client.evidencePost(API_HOST, VOUCHER_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("构建证据链结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 6. 创建原文存证（高级版）证据点 ===================

    /**
     * 创建原文存证（高级版）证据点
     * 接口: POST /evi-service/evidence/v1/sp/segment/original-adv/url
     * 返回: evid（H开头）, url（待保全文档上传Url）
     */
    @Test
    public void testCreateSegmentOriginalAdvanced() throws Exception {
        File file = new File(FILE_PATH);
        byte[] fileBytes = Files.readAllBytes(file.toPath());

        // content: 待保全文档信息
        Map<String, Object> contentJSON = new HashMap<>();
        contentJSON.put("contentDescription", file.getName());
        contentJSON.put("contentLength", fileBytes.length);
        contentJSON.put("contentBase64Md5", EsignOpenApiClient.getContentMD5(fileBytes));

        // segmentData: 签署人信息（Json字符串形式）
        Map<String, Object> segmentDataJSON = new HashMap<>();
        segmentDataJSON.put("CompanyName_0", "测试公司");
        segmentDataJSON.put("CompanySocialCreditCode_0", "91350100M0001XXXX1");
        segmentDataJSON.put("CompanySealKeeperMobile_0", "13800138000");

        Map<String, Object> param = new HashMap<>();
        param.put("segmentTempletId", SEGMENT_TEMPLET_ID);
        param.put("segmentData", JSON.toJSONString(segmentDataJSON));
        param.put("content", contentJSON);

        String result = client.evidencePost(API_HOST, ORIGINAL_ADV_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("创建原文存证证据点结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 7. 上传待存证文档 ===================

    /**
     * 待存证文档上传
     * 使用创建原文存证返回的 url，PUT 方式上传文件
     */
    @Test
    public void testUploadOriginalDocument() throws Exception {
        File file = new File(FILE_PATH);
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        String contentMD5 = EsignOpenApiClient.getContentMD5(fileBytes);

        int statusCode = client.evidencePut(FILE_UPLOAD_URL, fileBytes, contentMD5);
        System.out.println("上传待存证文档结果: statusCode=" + statusCode + " (200=成功)");
    }

    // =================== 8. 关联证据点到证据链 ===================

    /**
     * 关联证据点到证据链上
     * 接口: POST /evi-service/evidence/v1/sp/scene/append
     */
    @Test
    public void testAppendEvidence() throws Exception {
        List<Map<String, String>> linkIds = new ArrayList<>();

        // 证据点编号（H开头）
        Map<String, String> ids0 = new HashMap<>();
        ids0.put("type", "0");
        ids0.put("value", H_EVID);
        linkIds.add(ids0);

        // 签署记录ID（SignServiceId）
        Map<String, String> signService = new HashMap<>();
        signService.put("type", "1");
        signService.put("value", SIGN_SERVICE_ID);
        linkIds.add(signService);

        Map<String, Object> param = new HashMap<>();
        param.put("evid", CEVID);
        param.put("linkIds", linkIds);

        String result = client.evidencePost(API_HOST, VOUCHER_APPEND_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("关联证据点到证据链结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 9. 场景式存证编号关联到指定用户 ===================

    /**
     * 场景式存证编号关联到指定用户（以便指定用户日后可以顺利出证）
     * 接口: POST /evi-service/evidence/v1/sp/scene/relate
     */
    @Test
    public void testRelateSceneEvIdWithUser() throws Exception {
        List<Map<String, String>> certificates = new ArrayList<>();

        Map<String, String> cert = new HashMap<>();
        cert.put("type", "CODE_USC");
        cert.put("name", "测试公司");
        cert.put("number", "91350100M0001XXXX1");
        certificates.add(cert);

        Map<String, Object> param = new HashMap<>();
        param.put("evid", CEVID);
        param.put("certificates", certificates);

        String result = client.evidencePost(API_HOST, RELATE_API, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("关联用户结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 10. 申请数据存证证明 ===================

    /**
     * 申请数据存证证明
     * 接口: POST /v1/bridge/issueReport/apply
     */
    @Test
    public void testApplyIssueReport() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put("eid", CEVID);
        param.put("number", "91350100M0001XXXX1");
        param.put("type", "CODE_USC");

        String result = client.evidencePost(ISSUE_REPORT_HOST, APPLY_ISSUE_REPORT_URL, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("申请数据存证证明结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 11. 查询数据存证出证记录 ===================

    /**
     * 查看数据存证出证记录
     * 接口: POST /v1/bridge/issueReport/query
     */
    @Test
    public void testQueryIssueReport() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put("reportId", REPORT_ID);

        String result = client.evidencePost(ISSUE_REPORT_HOST, QUERY_ISSUE_REPORT_URL, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("查询数据存证出证记录结果: " + JSON.toJSONString(JSON.parse(result)));
    }

    // =================== 12. 获取存证证明查看页面URL ===================

    /**
     * 拼接存证证明查看页面完整Url
     * 该 URL 包含签名，可直接在浏览器中打开查看存证信息
     */
    @Test
    public void testGetViewCertificateInfoUrl() throws Exception {
        String type = "CODE_USC";
        String number = "91350100M0001XXXX1";

        // true: timestamp 为链接的失效时间（设置一个较远的未来时间）
        // false: timestamp 为链接的生效时间（30分钟后失效）
        String timestamp = String.valueOf(System.currentTimeMillis());
        String reverse = "true";

        StringBuilder param = new StringBuilder();
        param.append("id=").append(CEVID);
        param.append("&projectId=").append(PROJECT_ID);
        param.append("&timestamp=").append(timestamp);
        param.append("&reverse=").append(reverse);
        param.append("&type=").append(type);
        param.append("&number=").append(number);

        String signature = EsignOpenApiClient.doSignatureHex(param.toString(), PROJECT_SECRET);
        String url = VIEW_PAGE_HOST + VIEW_PAGE_URL + "?" + param.toString() + "&signature=" + signature;

        System.out.println("存证证明查看页面URL: " + url);
    }

    // =================== 13. 获取文件上传地址（独立接口） ===================

    /**
     * 获取文件上传地址
     * 接口: POST /v1/files/getUploadUrl
     * 返回: fileId, uploadUrl（拿到 uploadUrl 后再用 PUT 上传文件）
     */
    @Test
    public void testGetUploadUrl() throws Exception {
        File file = new File(FILE_PATH);
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        String contentMD5 = EsignOpenApiClient.getContentMD5(fileBytes);

        Map<String, Object> param = new HashMap<>();
        param.put("contentMd5", contentMD5);
        param.put("contentType", "application/octet-stream");
        param.put("fileName", file.getName());
        param.put("fileSize", fileBytes.length);
        param.put("convert2Pdf", false);

        String result = client.evidencePost(API_HOST, GET_UPLOAD_URL, PROJECT_ID, PROJECT_SECRET, param);
        System.out.println("获取文件上传地址结果: " + JSON.toJSONString(JSON.parse(result)));
    }
}
