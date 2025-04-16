package com.lion.system.service;

import com.lion.system.domain.AppGive;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 分享 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
public interface IAppGiveService extends IService<AppGive> {

    /**
     * 转发的数量
     */
    Integer giveCount(Integer type, Integer moduleId);

}
