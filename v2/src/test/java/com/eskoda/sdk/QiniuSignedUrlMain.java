package com.eskoda.sdk;

import com.qiniu.util.Auth;

/**
 * 七牛私有文件签名下载工具
 * 用法：将 fp_material_file.path 的值填入 FILE_PATH 变量，运行 main 方法即可得到可访问的签名 URL
 */
public class QiniuSignedUrlMain {

    // ========== 七牛云配置（从 application-local.yml 获取） ==========
    private static final String ACCESS_KEY = "BzDkpyEeUNKVhvJn5spXnnwzQXYBnS034DXkbP3U";
    private static final String SECRET_KEY = "tZBXqnjKq4SpTyGtH_W2yQJh_mfBJCpsf1aKDk2P";
    // 私密空间域名
    private static final String PRIVATE_DOMAIN = "https://secure.maihaoche.com/";

    public static void main(String[] args) throws Exception {
        // ========== 请修改这里：填入你从 fp_material_file 查到的 path 值 ==========
        String filePath = "https://secure.maihaoche.com/1780556349021/3b12211a-e504-4ea9-8aa6-e96538cd983b.pdf";

        // 如果 path 是相对路径（如 "UUID.pdf"），拼接域名
        String fullUrl;
        if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
            fullUrl = filePath;
        } else {
            fullUrl = PRIVATE_DOMAIN + filePath;
        }
        // 统一转 HTTPS
        if (fullUrl.startsWith("http://")) {
            fullUrl = "https://" + fullUrl.substring(7);
        }

        System.out.println("原始文件URL: " + fullUrl);

        // 使用七牛 SDK 生成签名 URL（有效期 30 天）
        Auth auth = Auth.create(ACCESS_KEY, SECRET_KEY);
        long expiresInSeconds = 30 * 24 * 60 * 60L; // 30天
        String signedUrl = auth.privateDownloadUrl(fullUrl, expiresInSeconds);

        System.out.println("\n========== 签名下载URL（30天有效） ==========");
        System.out.println(signedUrl);
        System.out.println("\n将上面的 URL 粘贴到浏览器或使用 curl 下载：");
        System.out.println("curl -o contract.pdf \"" + signedUrl + "\"");
    }
}
