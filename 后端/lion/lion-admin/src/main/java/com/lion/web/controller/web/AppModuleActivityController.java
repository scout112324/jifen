package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppActivityEntry;
import com.lion.system.domain.AppModuleActivity;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppActivityEntryService;
import com.lion.system.service.IAppModuleActivityService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 同城活动控制
 */
@RestController
@RequestMapping("/web/activity")
public class AppModuleActivityController extends BaseController {

    @Resource
    private IAppModuleActivityService appModuleActivityService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppActivityEntryService appActivityEntryService;

    /**
     * 获取同城活动列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleActivity> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent())
                    .or().like("title", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            queryWrapper.like("place", appAdviceListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleActivity> list = appModuleActivityService.list(queryWrapper);
        for (AppModuleActivity moduleActivity : list) {
            AppUser userByUserId = appUserService.getUserByUserId(moduleActivity.getUserId());
            if (userByUserId != null) {
                moduleActivity.setNickname(userByUserId.getNickname());
                moduleActivity.setPhoto(userByUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 修改活动（主要修改审核）
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleActivity appModuleUnused) {
        appModuleActivityService.updateById(appModuleUnused);
        return AjaxResult.success();
    }

    /**
     * 删除同城活动
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleActivityService.removeById(id);

        QueryWrapper<AppActivityEntry> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", id);
        appActivityEntryService.remove(queryWrapper);
        return AjaxResult.success();
    }


}
