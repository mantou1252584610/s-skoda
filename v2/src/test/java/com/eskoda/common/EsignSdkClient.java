package com.eskoda.common;

import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import com.timevale.esign.sdk.tech.v3.client.ServiceClientManager;
import com.timevale.tech.sdk.bean.HttpConnectionConfig;
import com.timevale.tech.sdk.bean.ProjectConfig;
import com.timevale.tech.sdk.bean.SignatureConfig;
import com.timevale.tech.sdk.constants.AlgorithmType;
import com.timevale.tech.sdk.constants.HttpType;

public class EsignSdkClient {
    private static ServiceClient serviceClient;

    public static synchronized void init() {
        if (serviceClient != null) {
            return;
        }
        try {
            ProjectConfig projectConfig = new ProjectConfig();
            projectConfig.setProjectId(Config.PROJECT_ID);
            projectConfig.setProjectSecret(Config.PROJECT_SECRET);
            projectConfig.setItsmApiUrl(Config.ITSM_API_URL);

            HttpConnectionConfig httpConfig = new HttpConnectionConfig();
            httpConfig.setHttpType(HttpType.valueOf(Config.HTTP_TYPE));
            httpConfig.setRetry(Config.RETRY);

            SignatureConfig signatureConfig = new SignatureConfig();
            signatureConfig.setAlgorithm(AlgorithmType.valueOf(Config.ALGORITHM));

            ServiceClientManager.registClient(projectConfig, httpConfig, signatureConfig);
            serviceClient = ServiceClientManager.get(Config.PROJECT_ID);
        } catch (Exception e) {
            throw new RuntimeException("初始化e签宝旧版SDK失败", e);
        }
    }

    public static ServiceClient getServiceClient() {
        if (serviceClient == null) {
            init();
        }
        return serviceClient;
    }
}
