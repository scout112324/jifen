package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lion.system.domain.AppGive;
import com.lion.system.mapper.AppGiveMapper;
import com.lion.system.service.IAppGiveService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 分享 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Service
public class AppGiveServiceImpl extends ServiceImpl<AppGiveMapper, AppGive> implements IAppGiveService {

    /**
     * 转发的数量
     */
    @Override
    public Integer giveCount(Integer type, Integer moduleId) {
        QueryWrapper<AppGive> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        AppGive count = this.getOne(queryWrapper);
        return count == null ? 0 : count.getGiveCount();
    }
}
