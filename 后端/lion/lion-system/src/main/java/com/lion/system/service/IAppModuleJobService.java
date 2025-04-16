package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppModuleJob;
import com.lion.system.domain.res.JobRes;

import java.util.List;

/**
 * <p>
 * 兼职 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface IAppModuleJobService extends IService<AppModuleJob> {

    List<JobRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
