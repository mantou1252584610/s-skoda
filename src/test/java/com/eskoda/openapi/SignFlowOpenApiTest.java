package com.eskoda.openapi;

import com.eskoda.common.EsignOpenApiClient;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * e签宝新版OPEN API - 签署流程/意愿认证接口测试工具类
 */
public class SignFlowOpenApiTest {

    private EsignOpenApiClient client;

    @Before
    public void setUp() {
        client = new EsignOpenApiClient();
    }

    /**
     * 获取意愿地址（创建签署意愿认证）
     *
     * 参数:
     * - idNumber: 身份证号
     * - name: 姓名
     * - redirectUrl: 签署完成后重定向地址
     * - appScheme: APP跳转协议（可选）
     * - noticeDeveloperUrl: 异步通知地址（可选）
     * - from: 来源标识（可选）
     * - willDefaultType: 默认意愿方式（可选）
     * - willTypes: 支持的意愿方式列表（可选）
     * - signPwd: 签署密码（可选）
     */
    @Test
    public void testCreateSignAuth() throws Exception {
        String apiPath = "/v1/sign/willingness/createSignAuth";

        Map<String, Object> body = new HashMap<>();
        body.put("idNumber", "310101199001011234");
        body.put("name", "张三");
        body.put("redirectUrl", "https://www.example.com/callback");
        body.put("appScheme", "yourappscheme://");
        body.put("noticeDeveloperUrl", "https://www.example.com/notify");
        body.put("from", "YOUR_SOURCE");
        body.put("willDefaultType", "CODE");

        List<String> willTypes = new ArrayList<>();
        willTypes.add("CODE");
        willTypes.add("FACE");
        body.put("willTypes", willTypes);
        body.put("signPwd", "123456");

        String result = client.post(apiPath, body);
        System.out.println("获取意愿地址结果: " + result);
    }

    /**
     * 获取意愿结果
     *
     * 参数:
     * - bizId: 业务ID（创建意愿时返回的bizId）
     */
    @Test
    public void testQueryWillAuthResult() throws Exception {
        String apiPath = "/v1/sign/willingness/queryWillAuthResult";

        Map<String, Object> body = new HashMap<>();
        body.put("bizId", "YOUR_BIZ_ID");

        String result = client.post(apiPath, body);
        System.out.println("获取意愿结果: " + result);
    }
}
