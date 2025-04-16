package com.lion.web.controller.web;

import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.system.domain.AppWithdrawal;
import com.lion.system.domain.query.AppWithdrawalListQuery;
import com.lion.system.service.IAppWithdrawalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/withdrawal")
public class AppWithdrawalController extends BaseController {

    @Resource
    private IAppWithdrawalService appWithdrawalService;

    /**
     * 获取提现列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppWithdrawalListQuery appWithdrawalListQuery) {
        startPage();
        List<AppWithdrawal> list = appWithdrawalService.list(appWithdrawalListQuery);
        for (AppWithdrawal appWithdrawal : list) {
            appWithdrawal.setRealMoney(appWithdrawal.getMoney() / 100.0);
        }
        return getDataTable(list);
    }

    /**
     * 修改提现状态
     */
    @GetMapping("/status")
    public AjaxResult status(@RequestParam("id") Integer id, @RequestParam("status") Integer status) {
        AppWithdrawal appWithdrawal = new AppWithdrawal();
        appWithdrawal.setStatus(status);
        appWithdrawal.setId(id);
        appWithdrawalService.updateById(appWithdrawal);
        return success();
    }

}
