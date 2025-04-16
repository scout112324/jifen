package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppChatMsg;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ChatListRes;
import com.lion.system.domain.res.MsgListRes;
import com.lion.system.websocket.AcceptMessageContent;

import java.util.List;

/**
 * <p>
 * 聊天记录 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-30
 */
public interface IAppChatMsgService extends IService<AppChatMsg> {

    AppUser saveMsg(AcceptMessageContent messageContent, String openId);

    List<MsgListRes> list(String openId, String search, Integer pageNum, Integer pageSize);

    List<ChatListRes> chat(String openId, Integer userId, Integer pageNum, Integer pageSize);

    void read(String openId, Integer all, Integer userId);
}
