package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.res.CommentChildrenListRes;
import com.lion.system.domain.res.CommentListRes;
import com.lion.system.service.IAppCommentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/app/comment")
public class CommentController extends APPController {

    @Resource
    private IAppCommentService appCommentService;


    /**
     * 评论
     */
    @GetMapping("/add")
    public AjaxResult add(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId,
                          @RequestParam("content") String content, @RequestParam("level") Integer level,
                          @RequestParam(name = "id", required = false) Integer id) {
        appCommentService.addComment(getOpenId(), type, moduleId, content, level, id);
        return success();
    }

    /**
     * 获取一级评论列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId,
                           @RequestParam(name = "pageNum", required = false) Integer pageNum, @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        CommentListRes commentListRes = appCommentService.commentList(type, moduleId, pageNum, pageSize);
        return success(commentListRes);
    }

    /**
     * 获取二级评论列表
     */
    @GetMapping("/childrenList")
    public AjaxResult childrenList(@RequestParam("id") Integer id, @RequestParam(name = "pageNum", required = false) Integer pageNum, @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<CommentChildrenListRes> commentListRes = appCommentService.commentChildrenList(id, pageNum, pageSize);
        return success(commentListRes);
    }

}
