package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.GoodsStatusEnum;
import com.lion.common.utils.DateUtils;
import com.lion.system.domain.*;
import com.lion.system.domain.res.HomeRes;
import com.lion.system.service.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 首页
 */
@RestController
@RequestMapping("/web/home")
public class AppHomeController extends BaseController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppModuleBigService appModuleBigService;

    @Resource
    private IAppModuleActivityService appModuleActivityService;

    @Resource
    private IAppModuleCrowdService appModuleCrowdService;

    @Resource
    private IAppModuleFindService appModuleFindService;

    @Resource
    private IAppModuleHouseService appModuleHouseService;

    @Resource
    private IAppModuleIntservService appModuleIntservService;

    @Resource
    private IAppModuleJobService appModuleJobService;

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    /**
     * 获取统计信息
     */
    @GetMapping("/list")
    public AjaxResult list() {
        HomeRes homeRes = new HomeRes();
        homeRes.setAllPublic(count(true));
        homeRes.setTodayPublic(count(false));
        homeRes.setAllUser(allUser());
        homeRes.setTodayUser(todayUser());
        return success(homeRes);
    }

    public Integer count(boolean flag) {
        long reCount = 0L;
        QueryWrapper<AppModuleBig> moduleBigQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleBigQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleBigService.count(moduleBigQueryWrapper);

        QueryWrapper<AppModuleActivity> moduleActivityQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleActivityQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleActivityService.count(moduleActivityQueryWrapper);

        QueryWrapper<AppModuleCrowd> moduleCrowdQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleCrowdQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleCrowdService.count(moduleCrowdQueryWrapper);

        QueryWrapper<AppModuleFind> moduleFindQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleFindQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleFindService.count(moduleFindQueryWrapper);

        QueryWrapper<AppModuleHouse> moduleHouseQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleHouseQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleHouseService.count(moduleHouseQueryWrapper);

        QueryWrapper<AppModuleIntserv> moduleIntservQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleIntservQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleIntservService.count(moduleIntservQueryWrapper);

        QueryWrapper<AppModuleJob> moduleJobQueryWrapper = new QueryWrapper<>();
        if (!flag) {
            moduleJobQueryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleJobService.count(moduleJobQueryWrapper);

        QueryWrapper<AppModuleUnused> queryWrapper = new QueryWrapper<>();
        queryWrapper.ne("status", GoodsStatusEnum.DELETE.getCode());
        if (!flag) {
            queryWrapper.ge("create_time", DateUtils.today());
        }
        reCount += appModuleUnusedService.count(queryWrapper);


        return (int) reCount;
    }

    public Integer allUser() {
        QueryWrapper<AppUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_delete", 0);
        long count = appUserService.count(queryWrapper);
        return (int)count;
    }

    public Integer todayUser() {
        QueryWrapper<AppUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_delete", 0);
        queryWrapper.ge("activity_time", DateUtils.today());
        long count = appUserService.count(queryWrapper);
        return (int)count;
    }

}
