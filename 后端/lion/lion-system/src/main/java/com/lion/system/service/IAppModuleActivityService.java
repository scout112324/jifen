package com.lion.system.service;

import com.lion.system.domain.AppModuleActivity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.res.ActivityRes;

import java.util.List;

/**
 * <p>
 * 报名活动 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
public interface IAppModuleActivityService extends IService<AppModuleActivity> {

    List<ActivityRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
