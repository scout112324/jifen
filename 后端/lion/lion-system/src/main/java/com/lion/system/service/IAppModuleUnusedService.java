package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.res.HomeUnusedRes;

import java.util.List;

/**
 * <p>
 * 闲置物品 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
public interface IAppModuleUnusedService extends IService<AppModuleUnused> {

    /**
     * 生活圈
     */
    List<HomeUnusedRes> homeList(String openId, String search, Integer pageNum, Integer pageSize, boolean isShow, Integer selectType, boolean free);

    Integer getUserId(Integer type, Integer moduleId);
}
