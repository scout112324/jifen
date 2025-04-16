package com.lion.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleActivity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 报名活动 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
public interface AppModuleActivityMapper extends BaseMapper<AppModuleActivity> {

    // 获取用户收藏
    List<AppModuleActivity> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleActivity> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取自己已经报名的活动
    List<AppModuleActivity> getActivityList(@Param("userId") Integer userId, @Param("isStart") Integer isStart,
                                            @Param("search") String search, @Param("nowTime") String nowTime);

}
