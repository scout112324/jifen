package com.lion.system.mapper;

import com.lion.system.domain.AppModuleArticle;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleJob;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 咨询 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-25
 */
public interface AppModuleArticleMapper extends BaseMapper<AppModuleArticle> {

    // 获取用户收藏
    List<AppModuleArticle> getStarList(@Param("userId") Integer userId, @Param("type") Integer type);

    // 获取用户点赞
    List<AppModuleArticle> getSupportList(@Param("userId") Integer userId, @Param("type") Integer type);

}
