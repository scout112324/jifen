package com.lion.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lion.common.utils.BaiDuUtils;
import com.lion.common.utils.HttpRESTDataClient;
import com.lion.common.utils.StringUtils;
import com.lion.common.utils.http.HttpUtils;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.WxVo;
import com.lion.system.mapper.AppUserMapper;
import com.lion.system.service.IAppUserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.io.IOException;
import java.util.Date;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-18
 */
@Service
public class AppUserServiceImpl extends ServiceImpl<AppUserMapper, AppUser> implements IAppUserService {

    @Value("${wx.accessUrl}")
    private String accessUrl;

    @Value("${wx.appId}")
    private String appId;

    @Value("${wx.appSecret}")
    private String appSecret;

    public static final String SEND_INFO_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";


    /**
     * 通过openid获取用户的信息
     */
    @Override
    public AppUser getUserByOpenId(String openId) {
        QueryWrapper<AppUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("open_id", openId);
        AppUser one = this.getOne(queryWrapper);
        return one;
    }

    @Override
    public void sendMessage(String openId, String content) {
        // 1、获取 接口调用凭证
        String url = SEND_INFO_URL + getAccessToken();
        //拼接推送的模版
        WxVo wxMssVo = new WxVo();
        //用户的openId
        wxMssVo.setTouser(openId);
        //订阅消息模板id
        wxMssVo.setTemplate_id("JViBKC3Lz5vnOTHt2dG0OJ_aekh-NcAq7fU6kYJ2ej4");
        wxMssVo.setPage("pages/user/message/message");
        wxMssVo.setMiniprogram_stat("trial");
        wxMssVo.setLang("zh_CN");
        JSONObject m = new JSONObject();
        JSONObject object1 = new JSONObject();
        JSONObject object2 = new JSONObject();
        //下面的key是固定的就是"value"自己看接口api然后下面的val值就是发送的内容
        object1.put("value", "聊天消息");
        object2.put("value", content);
        //自己看自己小程序中生成的模板参数然后然后替换我写的key值
        m.put("thing1", object1);
        m.put("thing3", object2);
        wxMssVo.setData(m);
        HttpUtils.sendPost(url, JSONObject.toJSONString(wxMssVo));
    }

    public String getAccessToken() {
        String reqUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=APPID&secret=APPSECRET"
                .replaceAll("APPID", appId).replaceAll("APPSECRET", appSecret);
        String result = HttpUtils.sendGet(reqUrl);
        JSONObject jsonObject = JSONObject.parseObject(result);
        String access_token = (String) jsonObject.get("access_token");
        System.out.println(access_token);
        return access_token;
    }

    /**
     * 通过userId获取用户信息
     */
    @Override
    public AppUser getUserByUserId(Integer userId) {
        AppUser one = this.getById(userId);
        return one;
    }

    /**
     * 小程序授权登录
     */
    @Override
    public String login(String code) {
        String openId = "";
        String url = String.format(accessUrl, appId, appSecret, code);
        try {
            String response = HttpRESTDataClient.requestGet(url);
            JSONObject json = JSONObject.parse(response);
            if (!json.containsKey("errcode")) {
                String openid = json.get("openid").toString();
                openId = openid;
                // 获取用户信息
                AppUser user = this.getUserByOpenId(openid);
                // 用户为空则注册
                if (user == null) {
                    user = new AppUser();
                    user.setOpenId(openid);
                    user.setNickname("微信用户");
                    user.setPhoto("");
                    user.setPlace("上海市");
                    user.setCreateTime(new Date());
                    user.setActivityTime(new Date());
                    this.save(user);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return openId;
    }

    /**
     * 修改小程序的昵称以及头像
     */
    @Override
    public void update(String nickname, String photo, String openId) {
        AppUser userByOpenId = this.getUserByOpenId(openId);
        if (StringUtils.isNotEmpty(nickname)) {
            userByOpenId.setNickname(nickname);
            boolean che = BaiDuUtils.getChe(nickname);
            Assert.isTrue(che, "昵称违规");
        }
        if (StringUtils.isNotEmpty(photo)) {
            boolean che = BaiDuUtils.baiduCheckFile(photo);
            Assert.isTrue(che, "头像违规");
            userByOpenId.setPhoto(photo);
        }
        this.updateById(userByOpenId);
    }
}
