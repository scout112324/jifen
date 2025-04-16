package com.lion.system.websocket;


import com.alibaba.fastjson.JSONObject;
import com.lion.common.utils.ApplicationContextUtil;
import com.lion.common.utils.DateUtils;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppChatMsgService;
import com.lion.system.service.IAppUserService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/websocketxian/{openId}")
public class WebSocketService {

    private final Logger logger = LoggerFactory.getLogger(WebSocketService.class);

    /**
     * 保存连接信息
     */
    public static final Map<String, Session> CLIENTS = new ConcurrentHashMap<>();

    /**
     * 保存连接信息
     */
    public static Map<Session, String> sessionToToken = new ConcurrentHashMap<>();

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppChatMsgService appChatMsgService;

    @OnOpen
    public void onOpen(@PathParam("openId") String openId, Session session) {
        logger.info(session.getRequestURI().getPath() + "，打开连接开始：" + session.getId());

        //当前连接已存在，关闭
        if (CLIENTS.containsKey(openId)) {
            onClose(CLIENTS.get(openId));
        }

        CLIENTS.put(openId, session);
        sessionToToken.put(session, openId);
        logger.info(session.getRequestURI().getPath() + "，打开连接完成：" + session.getId());
    }

    @OnClose
    public void onClose(@PathParam("openId") String openId, Session session) {
        logger.info(session.getRequestURI().getPath() + "，关闭连接开始：" + session.getId());

        CLIENTS.remove(openId);
        sessionToToken.remove(session);
        logger.info(session.getRequestURI().getPath() + "，关闭连接完成：" + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        logger.info("前台发送消息：" + message);
        AcceptMessageContent messageContent = JSONObject.parseObject(message, AcceptMessageContent.class);
        // 1、将发送的消息存到数据库，且是未读状态
        // 获取用户的id
        String openId = sessionToToken.get(session);
        if (StringUtils.isEmpty(openId)) {
            onClose(session);
            return;
        }
        // 保存消息，返回发送方用户的id
        appChatMsgService = (IAppChatMsgService) ApplicationContextUtil.getBean("appChatMsgServiceImpl");
        AppUser appUser = appChatMsgService.saveMsg(messageContent, openId);
        // 2、判断接收方是否在线，在线的话进行推送
        appUserService = (IAppUserService) ApplicationContextUtil.getBean("appUserServiceImpl");
        AppUser userByUserId = appUserService.getUserByUserId(messageContent.getAcceptUserId());
        // 订阅消息
        appUserService.sendMessage(userByUserId.getOpenId(), appUser.getNickname() + ":" + messageContent.getMsg());
        Session acceptSession = CLIENTS.get(userByUserId.getOpenId());
        if (acceptSession == null) {
            return;
        }
        // 对消息进行组装
        SendMessageContent content = getSendMsg(messageContent, appUser);
        // 发送消息
        sendMessage(JSONObject.toJSONString(content), acceptSession);
    }

    @OnError
    public void onError(Throwable error) {
        logger.error(error.toString());
    }

    public void onClose(Session session) {
        try {
            session.close();
        } catch (IOException e) {
            logger.error("关闭连接异常：" + e);
        }
    }

    public void sendMessage(String message, Session session) {
        try {
            session.getAsyncRemote().sendText(message);
            logger.info("推送成功：" + message);
        } catch (Exception e) {
            logger.error("推送异常：" + e);
        }
    }

    public boolean sendMessage(String openId, String message) {
        try {
            Session session = CLIENTS.get(openId);
            session.getAsyncRemote().sendText(message);
            logger.info("推送成功：" + message);
            return true;
        } catch (Exception e) {
            logger.error("推送异常：" + e);
            return false;
        }
    }

    public SendMessageContent getSendMsg(AcceptMessageContent messageContent, AppUser appUser) {
        // 对发送的消息进行组装
        SendMessageContent content = new SendMessageContent();
        content.setMsg(messageContent.getMsg());
        content.setSendUserId(appUser.getId());
        content.setType(messageContent.getType());
        // 对日期进行处理
        String s = DateUtils.dateTimeMd(new Date());
        content.setTime(s);
        return content;
    }

}
