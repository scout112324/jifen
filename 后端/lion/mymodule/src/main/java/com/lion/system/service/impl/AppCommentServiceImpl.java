package com.lion.system.service.impl;

import com.lion.system.domain.AppComment;
import com.lion.system.mapper.AppCommentMapper;
import com.lion.system.service.IAppCommentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 评论 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Service
public class AppCommentServiceImpl extends ServiceImpl<AppCommentMapper, AppComment> implements IAppCommentService {

}
