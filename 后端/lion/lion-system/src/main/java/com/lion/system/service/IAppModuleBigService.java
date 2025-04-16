package com.lion.system.service;

import com.lion.system.domain.AppModuleBig;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.res.BigRes;

import java.util.List;

/**
 * <p>
 * 大件清运 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
public interface IAppModuleBigService extends IService<AppModuleBig> {

    List<BigRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
