package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppStar;

/**
 * <p>
 * 收藏表 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
public interface IAppStarService extends IService<AppStar> {

    /**
     * 判断用户是否收藏
     */
    boolean isStar(Integer userId, Integer type, Integer moduleId);

    /**
     * 收藏的数量
     */
    Integer starCount(Integer type, Integer moduleId);

}
