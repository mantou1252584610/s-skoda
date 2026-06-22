package com.eskoda.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();
    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("esign-config.properties")) {
            if (is == null) {
                throw new IllegalStateException("找不到 esign-config.properties");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("加载配置失败", e);
        }
    }

    public static final String PROJECT_ID = props.getProperty("esign.sdk.projectId");
    public static final String PROJECT_SECRET = props.getProperty("esign.sdk.projectSecret");
    public static final String ITSM_API_URL = props.getProperty("esign.sdk.itsmApiUrl");
    public static final String HTTP_TYPE = props.getProperty("esign.sdk.httpType", "HTTP");
    public static final int RETRY = Integer.parseInt(props.getProperty("esign.sdk.retry", "5"));
    public static final String ALGORITHM = props.getProperty("esign.sdk.algorithm", "HMACSHA256");

    public static final String OPENAPI_HOST = props.getProperty("esign.openapi.host");
    public static final String OPENAPI_APP_ID = props.getProperty("esign.openapi.appId");
    public static final String OPENAPI_APP_SECRET = props.getProperty("esign.openapi.appSecret");
}
