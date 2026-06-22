package com.eskoda.common;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.text.MessageFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * e签宝新版OPEN API客户端封装
 * 对应 skoda 中 EsignDemoTest / EsignTest 的签名鉴权方式
 *
 * 扩展支持：
 * 1. 存证接口（evidencePost / evidencePut）— X-timevale-project-id + HMACSHA256 Hex 签名
 * 2. 文件上传（multipart/form-data）
 * 3. Content-MD5 / SHA256 计算
 */
public class EsignOpenApiClient {

    private static final String CONFIG_FILE = "esign-config.properties";
    private static Properties props;

    private String host;
    private String appId;
    private String appSecret;

    static {
        props = new Properties();
        try (InputStream is = EsignOpenApiClient.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("加载配置文件失败: " + CONFIG_FILE, e);
        }
    }

    public EsignOpenApiClient() {
        this.host = getProp("esign.openapi.host", "https://openapi.esign.cn");
        this.appId = getProp("esign.openapi.appId");
        this.appSecret = getProp("esign.openapi.appSecret");
    }

    public EsignOpenApiClient(String host, String appId, String appSecret) {
        this.host = host;
        this.appId = appId;
        this.appSecret = appSecret;
    }

    // =================== 标准 OpenAPI 方法 ===================

    public String post(String apiPath, Map<String, Object> body) throws Exception {
        String url = host + apiPath;
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);
        String contentMD5 = doContentMD5(bodyJson);

        LinkedHashMap<String, String> headers = buildHeaders("POST", apiPath, contentMD5);
        HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API] POST {0} => {1}", apiPath, result));
        return result;
    }

    public String get(String apiPath) throws Exception {
        String url = host + apiPath;
        String contentMD5 = "";
        LinkedHashMap<String, String> headers = buildHeaders("GET", apiPath, contentMD5);
        HttpResponse response = HttpRequest.get(url)
                .addHeaders(headers)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API] GET {0} => {1}", apiPath, result));
        return result;
    }

    public String put(String apiPath, Map<String, Object> body) throws Exception {
        String url = host + apiPath;
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);
        String contentMD5 = doContentMD5(bodyJson);

        LinkedHashMap<String, String> headers = buildHeaders("PUT", apiPath, contentMD5);
        HttpResponse response = HttpRequest.put(url)
                .addHeaders(headers)
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API] PUT {0} => {1}", apiPath, result));
        return result;
    }

    public String postV2(String url, Map<String, Object> body) throws Exception {
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);
        String signature = doSignatureBase64(bodyJson, appSecret);

        HttpResponse response = HttpRequest.post(url)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("X-Tsign-Open-App-Id", appId)
                .header("X-Tsign-Open-Auth-Mode", "Signature")
                .header("X-Tsign-Open-Ca-Timestamp", String.valueOf(System.currentTimeMillis()))
                .header("X-Tsign-Open-Ca-Signature", signature)
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API-V2] POST {0} => {1}", url, result));
        return result;
    }

    public String postV2Simple(String url, Map<String, Object> body) throws Exception {
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);

        HttpResponse response = HttpRequest.post(url)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("X-Tsign-Open-App-Id", appId)
                .header("X-Tsign-Open-App-Secret", appSecret)
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API-V2-SIMPLE] POST {0} => {1}", url, result));
        return result;
    }

    public String postV1(String url, Map<String, Object> body) throws Exception {
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);
        String signature = doSignatureHex(bodyJson, appSecret);

        HttpResponse response = HttpRequest.post(url)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("X-timevale-project-id", appId)
                .header("X-timevale-signature", signature)
                .header("signature-algorithm", "HmacSHA256")
                .header("Charset", "UTF-8")
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API-V1] POST {0} => {1}", url, result));
        return result;
    }

    // =================== 存证接口方法 ===================

    /**
     * 存证接口 POST 请求
     * 签名方式：X-timevale-project-id + HMACSHA256 Hex
     */
    public String evidencePost(String apiHost, String apiPath, String projectId, String projectSecret, Map<String, Object> body) throws Exception {
        String bodyJson = body == null || body.isEmpty() ? "{}" : JSON.toJSONString(body);
        return evidencePost(apiHost, apiPath, projectId, projectSecret, bodyJson);
    }

    /**
     * 存证接口 POST 请求（直接传 JSON 字符串）
     */
    public String evidencePost(String apiHost, String apiPath, String projectId, String projectSecret, String bodyJson) throws Exception {
        String url = apiHost + apiPath;
        String signature = doSignatureHex(bodyJson, projectSecret);
        LinkedHashMap<String, String> headers = buildEvidenceHeaders(projectId, signature);
        HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .body(bodyJson)
                .timeout(30000)
                .execute();
        String result = response.body();
        System.out.println(MessageFormat.format("[EVIDENCE] POST {0} => {1}", apiPath, result));
        return result;
    }

    /**
     * 存证文件上传 PUT 请求
     * 用于：待存证文档上传（创建原文存证后返回的 url）
     */
    public int evidencePut(String fileUploadUrl, byte[] fileBytes, String contentMD5) throws Exception {
        LinkedHashMap<String, String> headers = buildEvidencePutHeaders(contentMD5);
        HttpResponse response = HttpRequest.put(fileUploadUrl)
                .addHeaders(headers)
                .body(fileBytes)
                .timeout(60000)
                .execute();
        int statusCode = response.getStatus();
        System.out.println(MessageFormat.format("[EVIDENCE] PUT {0} => status={1}", fileUploadUrl, statusCode));
        return statusCode;
    }

    // =================== 文件上传（multipart/form-data） ===================

    public String upload(String apiPath, File file, String fileParamName) throws Exception {
        String url = host + apiPath;
        String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
        String contentType = "multipart/form-data; boundary=" + boundary;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String lineEnd = "\r\n";
        String twoHyphens = "--";

        StringBuilder sb = new StringBuilder();
        sb.append(twoHyphens).append(boundary).append(lineEnd);
        sb.append("Content-Disposition: form-data; name=\"").append(fileParamName).append("\"; filename=\"").append(file.getName()).append("\"").append(lineEnd);
        sb.append("Content-Type: application/octet-stream").append(lineEnd);
        sb.append(lineEnd);
        baos.write(sb.toString().getBytes("UTF-8"));

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
        }

        baos.write(lineEnd.getBytes("UTF-8"));
        baos.write((twoHyphens + boundary + twoHyphens + lineEnd).getBytes("UTF-8"));

        byte[] bodyBytes = baos.toByteArray();

        LinkedHashMap<String, String> headers = buildHeaders("POST", apiPath, "", contentType);

        HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .body(bodyBytes)
                .timeout(30000)
                .execute();

        String result = response.body();
        System.out.println(MessageFormat.format("[OPEN-API] UPLOAD {0} => {1}", apiPath, result));
        return result;
    }

    // =================== 辅助方法 ===================

    /**
     * 计算文件 Content-MD5（MD5 二进制数组的 Base64 编码）
     */
    public static String getContentMD5(InputStream inputStream) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer, 0, 1024)) != -1) {
                md5.update(buffer, 0, length);
            }
            inputStream.close();
            return new String(Base64.encodeBase64(md5.digest()));
        } catch (Exception e) {
            throw new RuntimeException("计算Content-MD5失败", e);
        }
    }

    /**
     * 计算字节数组 Content-MD5
     */
    public static String getContentMD5(byte[] bytes) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(bytes);
            return new String(Base64.encodeBase64(md5.digest()));
        } catch (Exception e) {
            throw new RuntimeException("计算Content-MD5失败", e);
        }
    }

    /**
     * 计算文件 SHA256（十六进制小写字符串）
     */
    public static String getFileSHA256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer, 0, 1024)) != -1) {
                digest.update(buffer, 0, length);
            }
        }
        return byte2hex(digest.digest());
    }

    /**
     * 计算字符串 SHA256（十六进制小写字符串）
     */
    public static String getStringSHA256(String str) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(str.getBytes("UTF-8"));
        return byte2hex(digest.digest());
    }

    private static String byte2hex(byte[] data) {
        StringBuilder hash = new StringBuilder();
        String stmp;
        for (int n = 0; data != null && n < data.length; n++) {
            stmp = Integer.toHexString(data[n] & 0XFF);
            if (stmp.length() == 1) {
                hash.append('0');
            }
            hash.append(stmp);
        }
        return hash.toString();
    }

    // =================== 私有方法 ===================

    private LinkedHashMap<String, String> buildHeaders(String method, String apiPath, String contentMD5) throws Exception {
        return buildHeaders(method, apiPath, contentMD5, "application/json; charset=UTF-8");
    }

    private LinkedHashMap<String, String> buildHeaders(String method, String apiPath, String contentMD5, String contentType) throws Exception {
        String accept = "*/*";
        String date = "";
        String headersStr = "";

        StringBuffer sb = new StringBuffer();
        sb.append(method).append("\n").append(accept).append("\n").append(contentMD5).append("\n")
                .append(contentType).append("\n").append(date).append("\n");
        if ("".equals(headersStr)) {
            sb.append(headersStr).append(apiPath);
        } else {
            sb.append(headersStr).append("\n").append(apiPath);
        }
        String plaintext = sb.toString();
        String reqSignature = doSignatureBase64(plaintext, appSecret);
        long timeStamp = System.currentTimeMillis();

        LinkedHashMap<String, String> header = new LinkedHashMap<>();
        header.put("X-Tsign-Open-App-Id", appId);
        header.put("X-Tsign-Open-Auth-Mode", "Signature");
        header.put("X-Tsign-Open-Ca-Timestamp", String.valueOf(timeStamp));
        header.put("Accept", accept);
        header.put("Content-Type", contentType);
        header.put("X-Tsign-Open-Ca-Signature", reqSignature);
        if (contentMD5 != null && !contentMD5.isEmpty()) {
            header.put("Content-MD5", contentMD5);
        }
        return header;
    }

    private LinkedHashMap<String, String> buildEvidenceHeaders(String projectId, String signature) {
        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put("X-timevale-project-id", projectId);
        headers.put("X-timevale-signature", signature);
        headers.put("X-signature-algorithm", "HmacSHA256");
        headers.put("X-timevale-mode", "package");
        headers.put("Content-Type", "application/json");
        headers.put("Charset", "UTF-8");
        return headers;
    }

    private LinkedHashMap<String, String> buildEvidencePutHeaders(String contentMD5) {
        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-MD5", contentMD5);
        headers.put("Content-Type", "application/octet-stream");
        headers.put("Charset", "UTF-8");
        return headers;
    }

    public static String doContentMD5(String str) throws Exception {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        md5.update(str.getBytes("UTF-8"));
        byte[] md5Bytes = md5.digest();
        return new String(Base64.encodeBase64(md5Bytes), "UTF-8");
    }

    public static String doSignatureBase64(String message, String secret) throws Exception {
        String algorithm = "HmacSHA256";
        Mac hmacSha256 = Mac.getInstance(algorithm);
        byte[] keyBytes = secret.getBytes("UTF-8");
        byte[] messageBytes = message.getBytes("UTF-8");
        hmacSha256.init(new SecretKeySpec(keyBytes, 0, keyBytes.length, algorithm));
        byte[] digestBytes = hmacSha256.doFinal(messageBytes);
        return new String(Base64.encodeBase64(digestBytes), "UTF-8");
    }

    public static String doSignatureHex(String message, String secret) throws Exception {
        String algorithm = "HmacSHA256";
        Mac mac = Mac.getInstance(algorithm);
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes("UTF-8"), algorithm);
        mac.init(secretKey);
        mac.update(message.getBytes("UTF-8"));
        byte[] bytes = mac.doFinal();
        StringBuilder hash = new StringBuilder();
        String stmp;
        for (int n = 0; bytes != null && n < bytes.length; n++) {
            stmp = Integer.toHexString(bytes[n] & 0XFF);
            if (stmp.length() == 1) {
                hash.append('0');
            }
            hash.append(stmp);
        }
        return hash.toString();
    }

    private static String getProp(String key) {
        String val = props.getProperty(key);
        if (val == null || val.trim().isEmpty()) {
            throw new RuntimeException("配置项缺失: " + key);
        }
        return val.trim();
    }

    private static String getProp(String key, String defaultVal) {
        String val = props.getProperty(key);
        return val == null || val.trim().isEmpty() ? defaultVal : val.trim();
    }
}
