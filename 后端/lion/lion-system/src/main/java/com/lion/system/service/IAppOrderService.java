package com.lion.system.service;

import com.lion.system.domain.AppChatMsg;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.query.AppOrderListQuery;

import java.util.List;

/**
 * <p>
 * 订单 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-31
 */
public interface IAppOrderService extends IService<AppOrder> {

    List<AppOrder> list(AppOrderListQuery appOrderListQuery);

    List<AppModuleUnused> orderList(String search, Integer type,Integer userId);

    List<AppModuleUnused> saleOrderList(String search, Integer id);
}
