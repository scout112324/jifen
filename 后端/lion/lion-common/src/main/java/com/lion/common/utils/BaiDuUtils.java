package com.lion.common.utils;

import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class BaiDuUtils {

    public static String getToken() {
        // 获取token
        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "client_credentials");
        params.put("client_id", "client_id");
        params.put("client_secret", "client_secret");
        String request = RequestUtil.sendPostRequestByForm("https://aip.baidubce.com/oauth/2.0/token", params, null);
        JSONObject jsonObject = JSONObject.parseObject(request);
        String refresh_token = jsonObject.get("access_token").toString();
        return refresh_token;
    }

    // 获取返回的
    public static boolean getChe(String text) {
        try {
            String token = getToken();
            Map<String, String> params = new HashMap<>();
            params.put("access_token", token);
            params.put("text", text);
            String request = RequestUtil.sendPostRequestByForm("https://aip.baidubce.com/rest/2.0/solution/v1/text_censor/v2/user_defined", params, null);
            JSONObject jsonObject = JSONObject.parseObject(request);
            // 获取返回的数据
            int conclusionType = (int) jsonObject.get("conclusionType");
            return conclusionType == 1;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 图片校验（百度）
     */
    public static boolean baiduCheckFile(String imgUrl) {
        try {
            String token = getToken();
            Map<String, String> params = new HashMap<>();
            params.put("access_token", token);
            params.put("imgUrl", imgUrl);
            String request = RequestUtil.sendPostRequestByForm("https://aip.baidubce.com/rest/2.0/solution/v1/img_censor/v2/user_defined", params, null);
            com.alibaba.fastjson2.JSONObject jsonObject = com.alibaba.fastjson2.JSONObject.parseObject(request);
            // 获取返回的数据
            int conclusionType = (int) jsonObject.get("conclusionType");
            return conclusionType == 1;
        } catch (Exception e) {
            return true;
        }
    }

    public static boolean getChe1(String text) {
        return true;
    }

    public static void main(String[] args) {
        getChe("哈哈哈");
    }

}
