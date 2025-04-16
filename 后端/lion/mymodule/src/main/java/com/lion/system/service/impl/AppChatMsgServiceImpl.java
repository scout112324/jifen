package com.lion.system.service.impl;

import com.lion.system.domain.AppChatMsg;
import com.lion.system.mapper.AppChatMsgMapper;
import com.lion.system.service.IAppChatMsgService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
