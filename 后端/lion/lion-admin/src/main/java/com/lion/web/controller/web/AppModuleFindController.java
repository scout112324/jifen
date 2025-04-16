package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppModuleFindService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 寻人寻物控制
 */
@RestController
@RequestMapping("/web/find")
public class AppModuleFindController extends BaseController {

    @Resource
    private IAppModuleFindService appModuleFindService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取寻人寻物列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleFind> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            queryWrapper.like("place", appAdviceListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleFind> list = appModuleFindService.list(queryWrapper);
        for (AppModuleFind appModuleFind : list) {
            AppUser userByUserId = appUserService.getUserByUserId(appModuleFind.getUserId());
            if (userByUserId != null) {
                appModuleFind.setNickname(userByUserId.getNickname());
                appModuleFind.setPhoto(userByUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 修改寻人寻物（主要修改审核）
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleFind appModuleUnused) {
        appModuleFindService.updateById(appModuleUnused);
        return AjaxResult.success();
    }

    /**
     * 删除寻人寻物
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleFindService.removeById(id);
        return AjaxResult.success();
    }


}
