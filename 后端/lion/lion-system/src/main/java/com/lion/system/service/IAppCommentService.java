package com.lion.system.service;

import com.lion.system.domain.AppComment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.res.CommentChildrenListRes;
import com.lion.system.domain.res.CommentListRes;

import java.util.List;

/**
 * <p>
 * 评论 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
public interface IAppCommentService extends IService<AppComment> {


    void addComment(String openId, Integer type, Integer moduleId, String content, Integer level, Integer id);

    CommentListRes commentList(Integer type, Integer moduleId, Integer pageNum, Integer pageSize);

    List<CommentChildrenListRes> commentChildrenList(Integer id, Integer pageNum, Integer pageSize);

    int commentCount(Integer type, Integer moduleId);
}
