package com.lion.common.utils;

import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 调用REST接口并解析数据
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Component
public class HttpRESTDataClient {

    public static final Logger logger = LoggerFactory.getLogger(HttpRESTDataClient.class);

    private static final OkHttpClient client = new OkHttpClient();

    public static String requestGet(String url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

        return response.body().string();
    }

    public static String requestPost(String url, String postData) throws IOException {
        String postBody = postData;
        MediaType MEDIA_TYPE_MARKDOWN
                = MediaType.parse("text/xml; charset=utf-8");
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(MEDIA_TYPE_MARKDOWN, postBody))
                .build();

        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

        return response.body().string();
    }

    public static String msg_sec_check(String openId, String content, String accessToken) {
        OkHttpClient client = new OkHttpClient();

        String url = "https://api.weixin.qq.com/wxa/msg_sec_check?access_token=" + accessToken;
        MediaType JSON = MediaType.get("application/json; charset=utf-8");

        // 构建请求体
        String jsonBody = "{" +
                "\"scene\": 2," +
                "\"version\": 2," +
                "\"openid\": \"" + openId + "\"," +
                "\"content\":\"" + content + "\"" +
                "}";

        RequestBody body = RequestBody.create(JSON, jsonBody);

        // 创建POST请求
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            // 处理响应
            return response.body().string();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String requestPost(String url, String contentType, String postData) throws IOException {
        String postBody = postData;
        MediaType mediaType = MediaType.parse(contentType);
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(mediaType, postBody))
                .build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

        return response.body().string();
    }
}
