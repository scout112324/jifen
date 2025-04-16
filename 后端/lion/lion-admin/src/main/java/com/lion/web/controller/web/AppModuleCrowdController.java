package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.OpenOrCloseStatus;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleCrowd;
import com.lion.system.domain.query.AppCrowdListQuery;
import com.lion.system.service.IAppModuleCrowdService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/crowd")
public class AppModuleCrowdController extends BaseController {

    @Resource
    private IAppModuleCrowdService appModuleCrowdService;

    /**
     * 获取社群列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppCrowdListQuery appCrowdListQuery) {
        startPage();
        QueryWrapper<AppModuleCrowd> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appCrowdListQuery.getTitle())) {
            queryWrapper.like("title", appCrowdListQuery.getTitle());
        }
        if (StringUtils.isNotEmpty(appCrowdListQuery.getPlace())) {
            queryWrapper.like("place", appCrowdListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleCrowd> list = appModuleCrowdService.list(queryWrapper);
        return getDataTable(list);
    }

    /**
     * 增加社群
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppModuleCrowd appModuleCrowd) {
        appModuleCrowd.setCreateTime(new Date());
        appModuleCrowd.setIsShow(OpenOrCloseStatus.DISABLE.getCode());
        appModuleCrowdService.save(appModuleCrowd);
        return AjaxResult.success();
    }

    /**
     * 编辑社群
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleCrowd appModuleCrowd) {
        appModuleCrowdService.updateById(appModuleCrowd);
        return AjaxResult.success();
    }

    /**
     * 删除社群
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleCrowdService.removeById(id);
        return AjaxResult.success();
    }


}
