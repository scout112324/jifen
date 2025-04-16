package com.lion.system.service;

import com.lion.system.domain.AppModuleFind;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.res.FindRes;

import java.util.List;

/**
 * <p>
 * 寻人寻物 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface IAppModuleFindService extends IService<AppModuleFind> {

    List<FindRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
