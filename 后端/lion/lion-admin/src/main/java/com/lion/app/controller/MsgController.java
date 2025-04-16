package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.res.ChatListRes;
import com.lion.system.domain.res.MsgListRes;
import com.lion.system.service.IAppChatMsgService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/app/msg")
public class MsgController extends APPController {

    @Resource
    private IAppChatMsgService appChatMsgService;

    /**
     * 查询聊天列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(name = "search", required = false) String search,
                           @RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 20;
        }
        List<MsgListRes> res = appChatMsgService.list(getOpenId(), search, pageNum, pageSize);
        return success(res);
    }

    /**
     * 查询聊天记录
     */
    @GetMapping("/chat")
    public AjaxResult chat(@RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize,
                           @RequestParam(name = "userId", required = false) Integer userId) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 50;
        }
        List<ChatListRes> res = appChatMsgService.chat(getOpenId(), userId, pageNum, pageSize);
        return success(res);
    }

    /**
     * 已读未读
     * all为0代表全读
     * all为1代表读userId
     */
    @GetMapping("/read")
    public AjaxResult read(@RequestParam(name = "all", required = false) Integer all,
                           @RequestParam(name = "userId", required = false) Integer userId) {

        appChatMsgService.read(getOpenId(), all, userId);
        return success();
    }

}
