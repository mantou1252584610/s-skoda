package com.eskoda.sdkv3;

import com.eskoda.common.EsignSdkV3Client;
import com.timevale.esign.paas.tech.bean.request.OrganizeParam;
import com.timevale.esign.paas.tech.bean.request.PersonParam;
import com.timevale.esign.paas.tech.bean.request.QueryAccountInfoParam;
import com.timevale.esign.paas.tech.bean.request.UpdateOrganizeParam;
import com.timevale.esign.paas.tech.bean.request.UpdatePersonParam;
import com.timevale.esign.paas.tech.enums.AccountTypeEnum;
import com.timevale.esign.paas.tech.enums.AllIdNoTypeEnum;
import com.timevale.esign.paas.tech.enums.IdNoTypeEnum;
import com.timevale.esign.paas.tech.enums.OrganRegTypeEnum;
import com.timevale.esign.paas.tech.service.AccountService;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * e签宝3.0 SDK 账户接口测试
 */
public class AccountSdkV3Test {

    private static AccountService accountService;

    @BeforeClass
    public static void init() {
        accountService = EsignSdkV3Client.getServiceClient().accountService();
    }

    @Test
    public void testAddPersonAccount() {
        PersonParam person = new PersonParam();
        person.setName("张三");
        person.setIdNo("110101199001011234");
        person.setIdNoType(IdNoTypeEnum.MAINLAND);
        System.out.println("添加个人账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.addAccount(person)));
    }

    @Test
    public void testAddOrganizeAccount() {
        OrganizeParam org = new OrganizeParam();
        org.setName("测试企业");
        org.setOrgCode("91350100M0001XXXX1");
        org.setRegType(OrganRegTypeEnum.MERGE);
        System.out.println("添加企业账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.addAccount(org)));
    }

    @Test
    public void testGetAccountInfo() {
        String accountId = "7E2004AA9B064D64A443664009095772";
        System.out.println("查询账户信息: " + com.alibaba.fastjson.JSON.toJSONString(accountService.getAccountInfo(accountId, false)));
    }

    @Test
    public void testGetAccountInfoByQueryParam() {
        QueryAccountInfoParam param = new QueryAccountInfoParam();
        param.setIdNo("91330100MA28RMM138");
        param.setIdNoType(AllIdNoTypeEnum.MERGE);
        param.setType(AccountTypeEnum.ORGAN);
        System.out.println("根据QueryParam查询账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.getAccountInfo(param)));
    }

    @Test
    public void testUpdatePersonAccount() {
        UpdatePersonParam update = new UpdatePersonParam();
        update.setAccountId("请替换为实际accountId");
        System.out.println("更新个人账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.updateAccount(update)));
    }

    @Test
    public void testUpdateOrganizeAccount() {
        UpdateOrganizeParam update = new UpdateOrganizeParam();
        update.setAccountId("请替换为实际accountId");
        System.out.println("更新企业账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.updateAccount(update)));
    }

    @Test
    public void testDeleteAccount() {

        System.out.println("注销账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.deleteAccount("7CB2C8E1CA5245BAAF4D65380E2212F1")));
    }
}
