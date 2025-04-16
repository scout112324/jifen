package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppModuleJob;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppCrowdListQuery;
import com.lion.system.domain.res.JobRes;
import com.lion.system.service.IAppModuleJobService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 兼职控制
 */
@RestController
@RequestMapping("/web/job")
public class AppModuleJobController extends BaseController {

    @Resource
    private IAppModuleJobService appModuleJobService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取兼职表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppCrowdListQuery appCrowdListQuery) {
        startPage();
        QueryWrapper<AppModuleJob> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appCrowdListQuery.getTitle())) {
            queryWrapper.like("title", appCrowdListQuery.getTitle());
        }
        if (StringUtils.isNotEmpty(appCrowdListQuery.getPlace())) {
            queryWrapper.like("place", appCrowdListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleJob> list = appModuleJobService.list(queryWrapper);
        for (AppModuleJob appModuleFind : list) {
            AppUser userByUserId = appUserService.getUserByUserId(appModuleFind.getUserId());
            if (userByUserId != null) {
                appModuleFind.setNickname(userByUserId.getNickname());
                appModuleFind.setPhoto(userByUserId.getPhoto());
            }
        }
        return getDataTable(list);
    }

    /**
     * 增加兼职
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppModuleJob appModuleJob) {
        appModuleJob.setCreateTime(new Date());
        appModuleJobService.save(appModuleJob);
        return AjaxResult.success();
    }

    /**
     * 编辑兼职
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleJob appModuleJob) {
        appModuleJobService.updateById(appModuleJob);
        return AjaxResult.success();
    }

    /**
     * 删除兼职
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleJobService.removeById(id);
        return AjaxResult.success();
    }


}
