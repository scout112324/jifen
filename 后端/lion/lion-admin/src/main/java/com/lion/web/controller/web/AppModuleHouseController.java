package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppModuleHouse;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppModuleHouseService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 房屋转让控制
 */
@RestController
@RequestMapping("/web/house")
public class AppModuleHouseController extends BaseController {

    @Resource
    private IAppModuleHouseService appModuleHouseService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取房屋转让列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleHouse> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            queryWrapper.like("place", appAdviceListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleHouse> list = appModuleHouseService.list(queryWrapper);
        for (AppModuleHouse appModuleHouse : list) {
            AppUser userByUserId = appUserService.getUserByUserId(appModuleHouse.getUserId());
            if (userByUserId != null) {
                appModuleHouse.setNickname(userByUserId.getNickname());
                appModuleHouse.setPhoto(userByUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 修改房屋转让（主要修改审核）
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleHouse appModuleUnused) {
        appModuleHouseService.updateById(appModuleUnused);
        return AjaxResult.success();
    }

    /**
     * 删除房屋转让
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleHouseService.removeById(id);
        return AjaxResult.success();
    }


}
