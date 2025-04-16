package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleActivity;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppModuleBigService;
import com.lion.system.service.IAppModuleFindService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 大件清运控制
 */
@RestController
@RequestMapping("/web/big")
public class AppModuleBigController extends BaseController {

    @Resource
    private IAppModuleBigService appModuleBigService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取大件清运列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleBig> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            queryWrapper.like("place", appAdviceListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleBig> list = appModuleBigService.list(queryWrapper);
        for (AppModuleBig appModuleBig : list) {
            AppUser userByUserId = appUserService.getUserByUserId(appModuleBig.getUserId());
            if (userByUserId != null) {
                appModuleBig.setNickname(userByUserId.getNickname());
                appModuleBig.setPhoto(userByUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 修改大件清运（主要修改审核）
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleBig appModuleUnused) {
        appModuleBigService.updateById(appModuleUnused);
        return AjaxResult.success();
    }

    /**
     * 删除大件清运
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleBigService.removeById(id);
        return AjaxResult.success();
    }


}
