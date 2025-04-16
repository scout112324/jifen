package com.lion.system.service;

import com.lion.system.domain.AppSupport;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 点赞表 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
public interface IAppSupportService extends IService<AppSupport> {

    /**
     * 判断用户是否点赞
     */
    boolean isSupport(Integer userId, Integer type, Integer moduleId);

    /**
     * 点赞的数量
     */
    Integer supportCount(Integer type, Integer moduleId);

}
