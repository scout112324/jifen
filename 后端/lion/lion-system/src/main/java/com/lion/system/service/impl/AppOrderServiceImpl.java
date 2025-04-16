package com.lion.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppOrderListQuery;
import com.lion.system.mapper.AppOrderMapper;
import com.lion.system.service.IAppOrderService;
import com.lion.system.service.IAppUserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 订单 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-31
 */
@Service
public class AppOrderServiceImpl extends ServiceImpl<AppOrderMapper, AppOrder> implements IAppOrderService {

    @Resource
    private AppOrderMapper appOrderMapper;

    @Resource
    private IAppUserService appUserService;

    /**
     * 查询订单列表
     */
    @Override
    public List<AppOrder> list(AppOrderListQuery appOrderListQuery) {
        List<AppOrder> res = appOrderMapper.list(appOrderListQuery);
        for (AppOrder re : res) {
            AppUser byId = appUserService.getById(re.getSaleid());
            re.setSaleNickName(byId.getNickname());
            re.setSalePhoto(byId.getPhoto());
        }
        return res;
    }

    @Override
    public List<AppModuleUnused> orderList(String search, Integer type, Integer userId) {
        return appOrderMapper.orderList(search, type, userId);
    }

    @Override
    public List<AppModuleUnused> saleOrderList(String search, Integer id) {
        return appOrderMapper.saleOrderList(search, id);
    }
}
