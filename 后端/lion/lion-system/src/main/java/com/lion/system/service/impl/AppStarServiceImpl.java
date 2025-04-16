package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lion.system.domain.AppStar;
import com.lion.system.mapper.AppStarMapper;
import com.lion.system.service.IAppStarService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 收藏表 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Service
public class AppStarServiceImpl extends ServiceImpl<AppStarMapper, AppStar> implements IAppStarService {

    /**
     * 判断用户是否收藏
     */
    @Override
    public boolean isStar(Integer userId, Integer type, Integer moduleId) {
        QueryWrapper<AppStar> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        long count = this.count(queryWrapper);
        return count > 0;
    }

    /**
     * 收藏的数量
     */
    @Override
    public Integer starCount(Integer type, Integer moduleId) {
        QueryWrapper<AppStar> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        long count = this.count(queryWrapper);
        return (int) count;
    }
}
