package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.system.domain.AppChatMsg;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppChatMsgListQuery;
import com.lion.system.domain.res.ChatListRes;
import com.lion.system.service.IAppChatMsgService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 聊天记录控制
 */
@RestController
@RequestMapping("/web/chatMsg")
public class AppChatMsgController extends BaseController {

    @Resource
    private IAppChatMsgService appChatMsgService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取聊天列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppChatMsgListQuery chatMsgListQuery) {
        startPage();
        QueryWrapper<AppChatMsg> queryWrapper = new QueryWrapper<>();
        if (chatMsgListQuery.getSendId() != null) {
            queryWrapper.eq("send_user_id", chatMsgListQuery.getSendId());
        }
        if (chatMsgListQuery.getAcceptId() != null) {
            queryWrapper.eq("accept_user_id", chatMsgListQuery.getAcceptId());
        }
        if (chatMsgListQuery.getContent() != null) {
            queryWrapper.like("msg", chatMsgListQuery.getContent());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppChatMsg> list = appChatMsgService.list(queryWrapper);
        for (AppChatMsg appChatMsg : list) {
            AppUser sendUserId = appUserService.getUserByUserId(appChatMsg.getSendUserId());
            if (sendUserId != null) {
                appChatMsg.setSendNickname(sendUserId.getNickname());
                appChatMsg.setSendPhoto(sendUserId.getPhoto());
            }
            AppUser acceptUserId = appUserService.getUserByUserId(appChatMsg.getAcceptUserId());
            if (sendUserId != null) {
                appChatMsg.setAcceptNickname(acceptUserId.getNickname());
                appChatMsg.setAcceptPhoto(acceptUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 查询聊天记录
     */
    @GetMapping("/chat")
    public AjaxResult chat(@RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize,
                           @RequestParam(name = "sendUserId", required = false) Integer sendUserId,
                           @RequestParam(name = "acceptUserId", required = false) Integer acceptUserId) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 500;
        }
        AppUser byId = appUserService.getById(sendUserId);
        List<ChatListRes> res = appChatMsgService.chat(byId.getOpenId(), acceptUserId, pageNum, pageSize);
        return success(res);
    }

    /**
     * 删除聊天列表
     *
     * @param id 聊天内容的id
     * @return 成功或者失败的内容
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appChatMsgService.removeById(id);
        return AjaxResult.success();
    }

}
