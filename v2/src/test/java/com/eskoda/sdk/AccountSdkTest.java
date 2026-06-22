package com.eskoda.sdk;

import com.eskoda.common.EsignSdkClient;
import com.timevale.esign.sdk.tech.bean.OrganizeBean;
import com.timevale.esign.sdk.tech.bean.PersonBean;
import com.timevale.esign.sdk.tech.bean.UpdateOrganizeBean;
import com.timevale.esign.sdk.tech.bean.UpdatePersonBean;
import com.timevale.esign.sdk.tech.impl.constants.DeleteParamType;
import com.timevale.esign.sdk.tech.service.AccountService;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;

/**
 * e签宝旧版SDK (2.x) 账户接口测试
 */
public class AccountSdkTest {

    private static AccountService accountService;

    @BeforeClass
    public static void init() {
        accountService = EsignSdkClient.getServiceClient().accountService();
    }

    @Test
    public void testAddPersonAccount() {
        PersonBean person = new PersonBean();
        person.setName("张三");
        person.setIdNo("110101199001011234");
        person.setPersonArea(0);
        person.setMobile("13800138000");
        System.out.println("添加个人账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.addAccount(person)));
    }

    @Test
    public void testAddOrganizeAccount() {
        OrganizeBean org = new OrganizeBean();
        org.setName("测试企业");
        org.setOrganCode("91350100M0001XXXX1");
        org.setOrganType(0);
        org.setUserType(2);
        System.out.println("添加企业账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.addAccount(org)));
    }

    @Test
    public void testGetAccountInfo() {
//        String accountId = "169D2DE883DB4C169661832B0624BABD";//临沧征途汽车销售服务有限公司
        String accountId = "18DC25C7CF534962A3B45A942BE8731C";//临沧征途汽车销售服务有限公司
//        String accountId = "43E71D482D9F4126805DAC99B3CCD3E5";//完成v3的企业

//        String accountId = "BD4EB6EC7407406B81A68E08FEABC0DD";//葫芦岛众腾汽车销售服务有限公司
        //{"accountBean":{"accountUid":"BD4EB6EC7407406B81A68E08FEABC0DD","mobile":"13504290227","organize":{"agentIdNo":"211402199501101017","agentName":"陈昌炫","licenseType":11,"name":"葫芦岛众腾汽车销售服务有限公司","organCode":"91211402MAE106EJ49","organType":1,"userType":1}},"errCode":0,"errShow":false,"msg":"成功"}
        //{"accountBean":{"accountUid":"169D2DE883DB4C169661832B0624BABD","organize":{"licenseType":11,"name":"临沧征途汽车销售服务有限公司","organCode":"91530900MAG06XFM4D","organType":0,"userType":0}},"errCode":0,"errShow":false,"msg":"成功"}
        System.out.println("查询账户信息: " + com.alibaba.fastjson.JSON.toJSONString(accountService.getAccountInfo(accountId)));
    }

    @Test
    public void testGetAccountInfoByIdNo() {
        String idNo = "91330110311314920L";
        System.out.println("根据证件号查询: " + com.alibaba.fastjson.JSON.toJSONString(accountService.getAccountInfoByIdNo(idNo, 0)));
    }

    @Test
    public void testUpdatePersonAccount() {
        String accountId = "请替换为实际accountId";
        UpdatePersonBean update = new UpdatePersonBean();
        System.out.println("更新个人账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.updateAccount(accountId, update, new ArrayList<DeleteParamType>())));
    }

    @Test
    public void testUpdateOrganizeAccount() {
        String accountId = "169D2DE883DB4C169661832B0624BABD";
        UpdateOrganizeBean updateOrganizeBean = new UpdateOrganizeBean();
        updateOrganizeBean.setAgentName("刘前飞");
        updateOrganizeBean.setAgentIdNo("429006198203050034");
        updateOrganizeBean.setEmail("");//邮箱地址，可空
        updateOrganizeBean.setMobile("");//手机号码,可空
        updateOrganizeBean.setName("");//机构名称,可空
        updateOrganizeBean.setOrganType(null);//单位类型,可空
        updateOrganizeBean.setUserType(null);//注册类型，可空
        updateOrganizeBean.setLegalName("");//法定代表姓名，当注册类型为2时必填
        updateOrganizeBean.setLegalIdNo("");//法定代表身份证号/护照号，当注册类型为2时必填
        updateOrganizeBean.setLegalArea(null);//法定代表人归属地，可空

//        updateOrganizeBean.setAgentName("");//代理人姓名，当注册类型为1时必填
//        updateOrganizeBean.setAgentIdNo("");//代理人身份证号，当注册类型为1时必填
        updateOrganizeBean.setAddress("");//公司地址
        updateOrganizeBean.setScope("");//经营范围
        System.out.println("更新企业账户: " + com.alibaba.fastjson.JSON.toJSONString(updateOrganizeBean));
        System.out.println("更新企业账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.updateAccount(accountId, updateOrganizeBean, new ArrayList<DeleteParamType>())));
    }

    @Test
    public void testDeleteAccount() {
        System.out.println("注销账户: " + com.alibaba.fastjson.JSON.toJSONString(accountService.deleteAccount("请替换为实际accountId")));
    }
}
