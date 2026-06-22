package com.eskoda.common;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;

import java.nio.charset.StandardCharsets;

/**
 * e签宝新OPEN API (openapi.esign.cn) HTTP客户端封装
 * 支持V1/V2多种鉴权方式以及标准 Content-MD5 + HMACSHA256 签名
 */
public class EsignOpenApiClient {

    private static final String APP_ID = Config.OPENAPI_APP_ID;
    private static final String APP_SECRET = Config.OPENAPI_APP_SECRET;
    private static final String HOST = Config.OPENAPI_HOST;

    /**
     * 标准POST（Content-MD5 + HMACSHA256）
     */
    public static String post(String apiUri, String jsonBody) {
        return request("POST", apiUri, jsonBody);
    }

    /**
     * 标准GET（Content-MD5 + HMACSHA256）
     */
    public static String get(String apiUri) {
        return request("GET", apiUri, null);
    }

    /**
     * 标准PUT（Content-MD5 + HMACSHA256）
     */
    public static String put(String apiUri, String jsonBody) {
        return request("PUT", apiUri, jsonBody);
    }

    /**
     * V1 POST：HMAC Hex签名（旧版开放平台部分接口）
     */
    public static String postV1(String apiUri, String jsonBody) {
        String method = "POST";
        String timestamp = String.valueOf(System.currentTimeMillis());
        String signStr = APP_ID + timestamp + method + apiUri;
        if (StrUtil.isNotBlank(jsonBody)) {
            signStr += jsonBody;
        }
        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, APP_SECRET.getBytes(StandardCharsets.UTF_8));
        String signature = hmac.digestHex(signStr);

        HttpRequest request = HttpRequest.post(HOST + apiUri)
                .header("X-Tsign-Open-App-Id", APP_ID)
                .header("X-Tsign-Open-Ca-Timestamp", timestamp)
                .header("X-Tsign-Open-Signature", signature)
                .header("Content-Type", "application/json; charset=UTF-8");
        if (StrUtil.isNotBlank(jsonBody)) {
            request.body(jsonBody);
        }
        try (HttpResponse response = request.execute()) {
            return response.body();
        }
    }

    /**
     * V2 POST：AppId + AppSecret 作为 Basic Auth（极简模式，部分接口）
     */
    public static String postV2Simple(String apiUri, String jsonBody) {
        String auth = Base64.encode((APP_ID + ":" + APP_SECRET).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.post(HOST + apiUri)
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/json; charset=UTF-8");
        if (StrUtil.isNotBlank(jsonBody)) {
            request.body(jsonBody);
        }
        try (HttpResponse response = request.execute()) {
            return response.body();
        }
    }

    /**
     * V2 POST：HMAC Base64 + timestamp（部分接口使用）
     */
    public static String postV2(String apiUri, String jsonBody) {
        String method = "POST";
        String timestamp = String.valueOf(System.currentTimeMillis());
        String contentMD5 = StrUtil.isBlank(jsonBody) ? "" : Base64.encode(DigestUtil.md5(jsonBody.getBytes(StandardCharsets.UTF_8)));
        String signStr = method + "\n" + "*/*" + "\n" + contentMD5 + "\n"
                + "application/json; charset=UTF-8" + "\n" + timestamp + "\n" + apiUri;

        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, APP_SECRET.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.encode(hmac.digest(signStr));

        HttpRequest request = HttpRequest.post(HOST + apiUri)
                .header("X-Tsign-Open-App-Id", APP_ID)
                .header("X-Tsign-Open-Ca-Timestamp", timestamp)
                .header("X-Tsign-Open-Signature", signature)
                .header("Content-MD5", contentMD5)
                .header("Content-Type", "application/json; charset=UTF-8");
        if (StrUtil.isNotBlank(jsonBody)) {
            request.body(jsonBody);
        }
        try (HttpResponse response = request.execute()) {
            return response.body();
        }
    }

    private static String request(String method, String apiUri, String jsonBody) {
        String accept = "*/*";
        String contentType = "application/json; charset=UTF-8";
        String contentMD5 = StrUtil.isBlank(jsonBody) ? "" : Base64.encode(DigestUtil.md5(jsonBody.getBytes(StandardCharsets.UTF_8)));
        String timestamp = String.valueOf(System.currentTimeMillis());

        // 标准签名字符串
        StringBuilder sb = new StringBuilder();
        sb.append(method).append("\n")
          .append(accept).append("\n")
          .append(contentMD5).append("\n")
          .append(contentType).append("\n")
          .append(timestamp).append("\n")
          .append(apiUri);

        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, APP_SECRET.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.encode(hmac.digest(sb.toString()));

        HttpRequest request;
        if ("GET".equalsIgnoreCase(method)) {
            request = HttpRequest.get(HOST + apiUri);
        } else if ("PUT".equalsIgnoreCase(method)) {
            request = HttpRequest.put(HOST + apiUri);
        } else {
            request = HttpRequest.post(HOST + apiUri);
        }

        request.header("X-Tsign-Open-App-Id", APP_ID)
               .header("X-Tsign-Open-Auth-Mode", "Signature")
               .header("X-Tsign-Open-Ca-Timestamp", timestamp)
               .header("X-Tsign-Open-Signature", signature)
               .header("Accept", accept)
               .header("Content-Type", contentType);

        if (StrUtil.isNotBlank(contentMD5)) {
            request.header("Content-MD5", contentMD5);
        }
        if (StrUtil.isNotBlank(jsonBody)) {
            request.body(jsonBody);
        }

        try (HttpResponse response = request.execute()) {
            return response.body();
        }
    }
}
