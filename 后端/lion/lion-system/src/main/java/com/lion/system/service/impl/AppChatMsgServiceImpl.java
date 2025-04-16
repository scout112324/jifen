package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.MsgStatusEnum;
import com.lion.common.utils.DateUtils;
import com.lion.system.domain.AppChatMsg;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ChatListRes;
import com.lion.system.domain.res.MsgListRes;
import com.lion.system.mapper.AppChatMsgMapper;
import com.lion.system.service.IAppChatMsgService;
import com.lion.system.service.IAppUserService;
import com.lion.system.websocket.AcceptMessageContent;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 聊天记录 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-30
 */
@Service
public class AppChatMsgServiceImpl extends ServiceImpl<AppChatMsgMapper, AppChatMsg> implements IAppChatMsgService {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private AppChatMsgMapper appChatMsgMapper;

    /**
     * 保存消息
     */
    @Override
    public AppUser saveMsg(AcceptMessageContent messageContent, String openId) {
        AppChatMsg appChatMsg = new AppChatMsg();
        appChatMsg.setType(messageContent.getType());
        appChatMsg.setAcceptUserId(messageContent.getAcceptUserId());

        AppUser userByOpenId = appUserService.getUserByOpenId(openId);

        appChatMsg.setSendUserId(userByOpenId.getId());
        appChatMsg.setSignFlag(MsgStatusEnum.unRead.getCode());
        appChatMsg.setMsg(messageContent.getMsg());
        appChatMsg.setCreateTime(new Date());

        // 存储相关的东西
        AppUser userByUserId = appUserService.getUserByUserId(messageContent.getAcceptUserId());
        if (userByOpenId.getId() > userByUserId.getId()) {
            appChatMsg.setSendAndAcceptOpenId(userByUserId.getOpenId() + "&" + userByOpenId.getOpenId());
        }else {
            appChatMsg.setSendAndAcceptOpenId(userByOpenId.getOpenId() + "&" + userByUserId.getOpenId());
        }
        this.save(appChatMsg);
        return userByOpenId;
    }

    /**
     * 返回消息列表
     */
    @Override
    public List<MsgListRes> list(String openId, String search, Integer pageNum, Integer pageSize) {
        // 查询用户的id
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        PageHelper.startPage(pageNum, pageSize);
        List<AppChatMsg> res = appChatMsgMapper.selectMsg(openId, search);
        // 组装返回的数据
        if (res == null || res.size() == 0) {
            return new ArrayList<>();
        }
        // 返回的数据
        List<MsgListRes> msgListResLiist = new ArrayList<>();
        for (AppChatMsg re : res) {
            AppChatMsg appChatMsg = appChatMsgMapper.selectById(re.getId());
            MsgListRes msgListRes = new MsgListRes();
            msgListRes.setMsg(appChatMsg.getMsg());
            msgListRes.setType(appChatMsg.getType());
            msgListRes.setTime(DateUtils.toDate(appChatMsg.getCreateTime()));
            // 获取对方的头像
            AppUser userByUserId;
            if (appChatMsg.getAcceptUserId().equals(userByOpenId.getId())) {
                userByUserId = appUserService.getUserByUserId(appChatMsg.getSendUserId());
            } else {
                userByUserId = appUserService.getUserByUserId(appChatMsg.getAcceptUserId());
            }
            msgListRes.setNickname(userByUserId.getNickname());
            msgListRes.setPhoto(userByUserId.getPhoto());
            msgListRes.setUserId(userByUserId.getId());
            // 查询未读消息的数量，如果发送方是自己的话，那说明未读消息为0
            if (appChatMsg.getSendUserId().equals(userByOpenId.getId())) {
                msgListRes.setUnReadCount(0);
            } else {
                QueryWrapper<AppChatMsg> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("send_user_id", appChatMsg.getSendUserId());
                queryWrapper.eq("accept_user_id", appChatMsg.getAcceptUserId());
                queryWrapper.eq("sign_flag", MsgStatusEnum.unRead.getCode());
                Long aLong = appChatMsgMapper.selectCount(queryWrapper);
                msgListRes.setUnReadCount(aLong.intValue());
            }
            msgListResLiist.add(msgListRes);
        }
        return msgListResLiist;
    }

    /**
     * 聊天记录
     */
    @Override
    public List<ChatListRes> chat(String openId, Integer userId, Integer pageNum, Integer pageSize) {
        // 查询对方的用户信息
        AppUser userByUserId = appUserService.getUserByUserId(userId);
        // 查询自己的用户信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        PageHelper.startPage(pageNum, pageSize);
        QueryWrapper<AppChatMsg> queryWrapper = new QueryWrapper<>();
        if (userByUserId.getId() > userByOpenId.getId()) {
            queryWrapper.eq("send_and_accept_open_id", userByOpenId.getOpenId() + "&" + userByUserId.getOpenId());
        }else {
            queryWrapper.eq("send_and_accept_open_id", userByUserId.getOpenId() + "&" + userByOpenId.getOpenId());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppChatMsg> appChatMsgs = appChatMsgMapper.selectList(queryWrapper);
        // 返回
        List<ChatListRes> res = new ArrayList<>();
        for (AppChatMsg appChatMsg : appChatMsgs) {
            ChatListRes build = ChatListRes.builder()
                    .msg(appChatMsg.getMsg())
                    .myUserId(userByOpenId.getId())
                    .myNickname(userByOpenId.getNickname())
                    .myPhoto(userByOpenId.getPhoto())
                    .sendNickname(userByUserId.getNickname())
                    .sendPhoto(userByUserId.getPhoto())
                    .sendType(appChatMsg.getType())
                    .sendUserId(userByUserId.getId())
                    .time(DateUtils.toDate(appChatMsg.getCreateTime()))
                    .type(appChatMsg.getType())
                    .build();
            // 如果是对方发送的发送类型为0
            if (appChatMsg.getSendUserId().equals(userByUserId.getId())) {
                build.setSendType(0);
            } else {
                build.setSendType(1);
            }
            res.add(build);
        }
        return res;
    }

    /**
     * 将消息状态设为已读
     */
    @Override
    public void read(String openId, Integer all, Integer userId) {
        // 查询自己的用户信息
        AppUser myUser = appUserService.getUserByOpenId(openId);
        UpdateWrapper<AppChatMsg> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("sign_flag", MsgStatusEnum.read.getCode());
        if (all.equals(0)) {
            updateWrapper.eq("accept_user_id", myUser.getId());
        } else {
            updateWrapper.eq("accept_user_id", myUser.getId());
            updateWrapper.eq("send_user_id", userId);
        }
        this.update(updateWrapper);
    }
}
