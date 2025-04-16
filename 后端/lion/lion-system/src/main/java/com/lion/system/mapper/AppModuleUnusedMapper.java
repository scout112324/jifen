package com.lion.system.mapper;

import com.lion.system.domain.AppModuleJob;
import com.lion.system.domain.AppModuleUnused;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 闲置物品 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
public interface AppModuleUnusedMapper extends BaseMapper<AppModuleUnused> {

    // 获取用户收藏
    List<AppModuleUnused> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleUnused> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
