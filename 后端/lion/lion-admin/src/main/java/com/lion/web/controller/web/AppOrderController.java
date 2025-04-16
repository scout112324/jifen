package com.lion.web.controller.web;

import com.lion.common.core.controller.BaseController;
import com.lion.common.core.page.TableDataInfo;
import com.lion.system.domain.AppChatMsg;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.query.AppOrderListQuery;
import com.lion.system.service.IAppOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 聊天记录控制
 */
@RestController
@RequestMapping("/web/order")
public class AppOrderController extends BaseController {

    @Resource
    private IAppOrderService appOrderService;

    /**
     * 获取交易记录列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppOrderListQuery appOrderListQuery) {
        startPage();
        List<AppOrder> list = appOrderService.list(appOrderListQuery);
        return getDataTable(list);
    }

}
