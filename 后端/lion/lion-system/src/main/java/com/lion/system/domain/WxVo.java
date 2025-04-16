package com.lion.system.domain;
 
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
 
/**
 * @author qiaolu
 * @date 2023/4/7 12:51
 */
@Data
public class WxVo {
    private String touser;
    private String template_id;
    private String page;
    private String access_token;
    private String request_url;
    private String miniprogram_stat;
    private String lang;
    private JSONObject data;
 
}