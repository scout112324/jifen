package com.lion.system.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.enums.OrderStatusEnum;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppOrderService;
import com.lion.system.service.IAppUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
public class ScheduledService {

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppOrderService appOrderService;

    @Scheduled(fixedRate = 60 * 1000)
    public void scheduled() {
        LocalDateTime fourteenDaysAgo = LocalDateTime.now().minus(14, ChronoUnit.DAYS);
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("pay_time", fourteenDaysAgo);
        queryWrapper.eq("pay_status", OrderStatusEnum.waitDelivery.getCode());
        List<AppOrder> list = appOrderService.list(queryWrapper);
        for (AppOrder appOrder : list) {

            appOrder.setPayStatus(OrderStatusEnum.Deliveried.getCode());
            appOrder.setBuyShow(1);
            appOrder.setSaleShow(1);
            appOrderService.updateById(appOrder);

            // 收货后需要增加卖家可用金额
            Integer unusedId = appOrder.getUnusedId();
            AppModuleUnused byId = appModuleUnusedService.getById(unusedId);
            AppUser appUser = appUserService.getById(byId.getUserId());
            if (appUser.getUseMoney() == null) {
                appUser.setUseMoney(byId.getPrice());
            } else {
                appUser.setUseMoney(appUser.getUseMoney() + byId.getPrice());
            }
            appUserService.updateById(appUser);
        }

    }
}