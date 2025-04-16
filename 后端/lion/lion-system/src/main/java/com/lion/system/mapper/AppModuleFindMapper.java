package com.lion.system.mapper;

import com.lion.system.domain.AppModuleFind;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleJob;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 寻人寻物 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface AppModuleFindMapper extends BaseMapper<AppModuleFind> {

    // 获取用户收藏
    List<AppModuleFind> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleFind> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
