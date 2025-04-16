package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.GoodsStatusEnum;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 闲置物品控制
 */
@RestController
@RequestMapping("/web/unused")
public class AppModuleUnusedController extends BaseController {

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取闲置物品列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleUnused> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            queryWrapper.like("place", appAdviceListQuery.getPlace());
        }
        queryWrapper.ne("status", GoodsStatusEnum.DELETE.getCode());
        queryWrapper.orderByDesc("create_time");
        List<AppModuleUnused> list = appModuleUnusedService.list(queryWrapper);
        for (AppModuleUnused appModuleUnused : list) {
            AppUser userByUserId = appUserService.getUserByUserId(appModuleUnused.getUserId());
            if (userByUserId != null) {
                appModuleUnused.setNickname(userByUserId.getNickname());
                appModuleUnused.setPhoto(userByUserId.getPhoto());
            }
            appModuleUnused.setRealPrice(appModuleUnused.getPrice() / 100.0);
        }
        return getDataTable(list);
    }

    /**
     * 修改闲置物品
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleUnused appModuleUnused) {
        appModuleUnusedService.updateById(appModuleUnused);
        return AjaxResult.success();
    }

    /**
     * 删除闲置物品
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        UpdateWrapper<AppModuleUnused> unusedUpdateWrapper = new UpdateWrapper<>();
        unusedUpdateWrapper.eq("id", id);
        unusedUpdateWrapper.set("status", GoodsStatusEnum.DELETE.getCode());
        appModuleUnusedService.update(unusedUpdateWrapper);
        return AjaxResult.success();
    }


}
