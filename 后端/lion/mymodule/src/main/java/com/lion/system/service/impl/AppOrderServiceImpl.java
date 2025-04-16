package com.lion.system.service.impl;

import com.lion.system.domain.AppOrder;
import com.lion.system.mapper.AppOrderMapper;
import com.lion.system.service.IAppOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
