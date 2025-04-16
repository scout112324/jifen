package com.lion.system.mapper;

import com.lion.system.domain.AppModuleBig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleJob;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 大件清运 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface AppModuleBigMapper extends BaseMapper<AppModuleBig> {

    // 获取用户收藏
    List<AppModuleBig> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleBig> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
