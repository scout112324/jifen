package com.lion.system.service;

import com.lion.system.domain.AppModuleHouse;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.res.BigRes;
import com.lion.system.domain.res.HouseRes;

import java.util.List;

/**
 * <p>
 * 房屋转让 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
public interface IAppModuleHouseService extends IService<AppModuleHouse> {

    List<HouseRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
