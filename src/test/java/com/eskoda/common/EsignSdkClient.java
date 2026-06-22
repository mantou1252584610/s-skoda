package com.eskoda.common;

import com.timevale.esign.sdk.tech.bean.result.Result;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import com.timevale.esign.sdk.tech.v3.client.ServiceClientManager;
import com.timevale.tech.sdk.bean.HttpConnectionConfig;
import com.timevale.tech.sdk.bean.ProjectConfig;
import com.timevale.tech.sdk.bean.SignatureConfig;
import com.timevale.tech.sdk.constants.AlgorithmType;
import com.timevale.tech.sdk.constants.HttpType;

import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.Properties;

/**
 * e签宝旧版SDK客户端封装
 * 对应 skoda 中 InitClientHelper + ServiceClient 的本地直连版本
 */
public class EsignSdkClient {

    private static final String CONFIG_FILE = "esign-config.properties";
    private static Properties props;

    private String projectId;
    private String projectSecret;
    private String itsmApiUrl;
    private HttpType httpType;
    private int retry;
    private AlgorithmType algorithmType;

    private ServiceClient serviceClient;

    static {
        props = new Properties();
        try (InputStream is = EsignSdkClient.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("加载配置文件失败: " + CONFIG_FILE, e);
        }
    }

    public EsignSdkClient() {
        this.projectId = getProp("esign.sdk.projectId");
        this.projectSecret = getProp("esign.sdk.projectSecret");
        this.itsmApiUrl = getProp("esign.sdk.itsmApiUrl");
        this.httpType = "HTTPS".equalsIgnoreCase(getProp("esign.sdk.httpType", "HTTP")) ? HttpType.HTTPS : HttpType.HTTP;
        this.retry = Integer.parseInt(getProp("esign.sdk.retry", "5"));
        this.algorithmType = "RSA".equalsIgnoreCase(getProp("esign.sdk.algorithm", "HMACSHA256")) ? AlgorithmType.RSA : AlgorithmType.HMACSHA256;
    }

    public EsignSdkClient(String projectId, String projectSecret, String itsmApiUrl) {
        this.projectId = projectId;
        this.projectSecret = projectSecret;
        this.itsmApiUrl = itsmApiUrl;
        this.httpType = HttpType.HTTP;
        this.retry = 5;
        this.algorithmType = AlgorithmType.HMACSHA256;
    }

    /**
     * 注册并获取ServiceClient
     */
    public ServiceClient getServiceClient() {
        if (serviceClient != null) {
            return serviceClient;
        }

        ProjectConfig proCfg = new ProjectConfig();
        proCfg.setProjectId(projectId);
        proCfg.setProjectSecret(projectSecret);
        proCfg.setItsmApiUrl(itsmApiUrl);

        HttpConnectionConfig httpConCfg = new HttpConnectionConfig();
        httpConCfg.setHttpType(httpType);
        httpConCfg.setRetry(retry);

        SignatureConfig signCfg = new SignatureConfig();
        signCfg.setAlgorithm(algorithmType);

        Result result = ServiceClientManager.registClient(proCfg, httpConCfg, signCfg);
        if (result.getErrCode() != 0) {
            String exMsg = MessageFormat.format("注册客户端失败: errCode={0}, msg={1}", result.getErrCode(), result.getMsg());
            throw new RuntimeException(exMsg);
        }

        serviceClient = ServiceClientManager.get(projectId);
        if (serviceClient == null) {
            throw new RuntimeException("获取ServiceClient失败");
        }
        System.out.println("[SDK] 客户端注册成功, projectId=" + projectId);
        return serviceClient;
    }

    /**
     * 关闭客户端
     */
    public void shutdown() {
        if (projectId != null) {
            try {
                ServiceClientManager.shutdown(projectId);
            } catch (Exception e) {
                // ignore
            }
            serviceClient = null;
            System.out.println("[SDK] 客户端已关闭, projectId=" + projectId);
        }
    }

    public String getProjectId() {
        return projectId;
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
