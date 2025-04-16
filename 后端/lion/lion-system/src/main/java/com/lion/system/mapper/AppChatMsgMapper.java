package com.lion.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppChatMsg;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 聊天记录 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-30
 */
public interface AppChatMsgMapper extends BaseMapper<AppChatMsg> {

    List<AppChatMsg> selectMsg(@Param("openId") String openId, @Param("search") String search);

}
