package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.OrganizeBean;
import com.timevale.esign.sdk.tech.bean.PersonBean;
import com.timevale.esign.sdk.tech.bean.UpdateOrganizeBean;
import com.timevale.esign.sdk.tech.bean.UpdatePersonBean;
import com.timevale.esign.sdk.tech.bean.result.AddAccountResult;
import com.timevale.esign.sdk.tech.bean.result.GetAccountProfileResult;
import com.timevale.esign.sdk.tech.bean.result.Result;
import com.timevale.esign.sdk.tech.impl.constants.LicenseQueryType;
import com.timevale.esign.sdk.tech.v3.client.ServiceClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * e签宝旧版SDK - 账户接口测试工具类
 *
 * 使用前请确认 esign-config.properties 中的配置正确
 * 每个 @Test 方法修改参数后即可直接运行
 */
public class AccountSdkTest {

    private EsignSdkClient client;
    private ServiceClient serviceClient;

    @Before
    public void setUp() {
        client = new EsignSdkClient();
        serviceClient = client.getServiceClient();
    }

    @After
    public void tearDown() {
        client.shutdown();
    }

    /**
     * 创建个人账户
     * 参数说明:
     * - name: 姓名
     * - idNo: 身份证号
     * - mobile: 手机号
     * - organType: 0个人
     * - userType: 0个人
     */
    @Test
    public void testAddPersonAccount() {
        PersonBean person = new PersonBean();
        person.setName("张三");
        person.setIdNo("310101199001011234");
        person.setMobile("13800138000");

        AddAccountResult result = serviceClient.accountService().addAccount(person);
        System.out.println("创建个人账户结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0) {
            System.out.println("accountId=" + result.getAccountId());
        }
    }

    /**
     * 创建企业账户
     * 参数说明:
     * - name: 企业名称
     * - organCode: 统一社会信用代码
     * - licenseType: 11-三证合一/五证合一, 12-组织机构代码证, 13-营业执照
     * - organType: 1企业
     * - userType: 1企业
     */
    @Test
    public void testAddOrganizeAccount() {
        OrganizeBean organize = new OrganizeBean();
        organize.setName("临沧征途汽车销售服务有限公司");
        organize.setOrganCode("91530900MAG06XFM4D");
        organize.setOrganType(1);
        organize.setUserType(1);

        AddAccountResult result = serviceClient.accountService().addAccount(organize);
        System.out.println("创建企业账户结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0) {
            System.out.println("accountId=" + result.getAccountId());
        }
    }

    /**
     * 根据accountId查询账户信息
     */
    @Test
    public void testGetAccountInfo() {
        // 修改为目标 accountId
        String accountId = "169D2DE883DB4C169661832B0624BABD";

        com.timevale.esign.sdk.tech.bean.result.GetAccountInfoResult result =
                serviceClient.accountService().getAccountInfo(accountId);
        System.out.println("查询账户信息结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0 && result.getAccountBean() != null) {
            System.out.println("账户信息: " + com.alibaba.fastjson.JSON.toJSONString(result.getAccountBean()));
        }
    }

    /**
     * 根据证件号查询账户信息
     * 参数说明:
     * - idNo: 证件号
     * - idNoType: 证件类型 LicenseQueryType.IDCARD(身份证), LICENSE(营业执照)等
     */
    @Test
    public void testGetAccountInfoByIdNo() {
        String idNo = "91530900MAG06XFM4D";
        LicenseQueryType idNoType = LicenseQueryType.MERGE;

        GetAccountProfileResult result = serviceClient.accountService().getAccountInfoByIdNo(idNo, idNoType);
        System.out.println("根据证件号查询结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
        if (result.getErrCode() == 0 && result.getAccountInfo() != null) {
            System.out.println("accountId=" + result.getAccountInfo().getAccountUid());
            System.out.println("name=" + result.getAccountInfo().getName());
            System.out.println("mobile=" + result.getAccountInfo().getMobile());
        }
    }

    /**
     * 更新个人账户信息
     */
    @Test
    public void testUpdatePersonAccount() {
        String accountId = "YOUR_ACCOUNT_ID";
        UpdatePersonBean person = new UpdatePersonBean();
        person.setName("张三三");
        person.setMobile("13800138001");

        Result result = serviceClient.accountService().updateAccount(accountId, person, null);
        System.out.println("更新个人账户结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }

    /**
     * 更新企业账户信息
     */
    @Test
    public void testUpdateOrganizeAccount() {
        String accountId = "YOUR_ACCOUNT_ID";
        UpdateOrganizeBean organize = new UpdateOrganizeBean();
        organize.setName("新公司名称");

        Result result = serviceClient.accountService().updateAccount(accountId, organize, null);
        System.out.println("更新企业账户结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }

    /**
     * 注销账户
     */
    @Test
    public void testDeleteAccount() {
        String accountId = "YOUR_ACCOUNT_ID";

        Result result = serviceClient.accountService().deleteAccount(accountId);
        System.out.println("注销账户结果: errCode=" + result.getErrCode() + ", msg=" + result.getMsg());
    }
}
