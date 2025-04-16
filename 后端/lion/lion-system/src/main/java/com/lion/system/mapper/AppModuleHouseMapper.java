package com.lion.system.mapper;

import com.lion.system.domain.AppModuleHouse;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleJob;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 房屋转让 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
public interface AppModuleHouseMapper extends BaseMapper<AppModuleHouse> {

    // 获取用户收藏
    List<AppModuleHouse> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleHouse> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
