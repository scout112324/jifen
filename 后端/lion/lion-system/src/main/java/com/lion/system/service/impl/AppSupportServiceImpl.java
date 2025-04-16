package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.system.domain.AppStar;
import com.lion.system.domain.AppSupport;
import com.lion.system.mapper.AppSupportMapper;
import com.lion.system.service.IAppSupportService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 点赞表 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Service
public class AppSupportServiceImpl extends ServiceImpl<AppSupportMapper, AppSupport> implements IAppSupportService {

    /**
     * 判断用户是否点赞
     */
    @Override
    public boolean isSupport(Integer userId, Integer type, Integer moduleId) {
        QueryWrapper<AppSupport> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        long count = this.count(queryWrapper);
        return count > 0;
    }

    /**
     * 点赞的数量
     */
    @Override
    public Integer supportCount(Integer type, Integer moduleId) {
        QueryWrapper<AppSupport> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        long count = this.count(queryWrapper);
        return (int) count;
    }
}
