package com.lion.system.mapper;

import com.lion.system.domain.AppModuleJob;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 兼职 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface AppModuleJobMapper extends BaseMapper<AppModuleJob> {

    // 获取用户收藏
    List<AppModuleJob> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleJob> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
