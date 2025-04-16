package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppIntserv;
import com.lion.system.domain.AppModuleIntserv;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppIntservService;
import com.lion.system.service.IAppModuleIntservService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 综合服务控制
 */
@RestController
@RequestMapping("/web/mIntserv")
public class AppModuleIntservController extends BaseController {

    @Resource
    private IAppModuleIntservService appModuleIntservService;

    @Resource
    private IAppIntservService appIntservService;

    /**
     * 获取综合服务表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppModuleIntserv> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        if (StringUtils.isNotEmpty(appAdviceListQuery.getPlace())) {
            String[] split = appAdviceListQuery.getPlace().split(",");
            String place = split[split.length - 1];
            queryWrapper.like("details_place", place);
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleIntserv> list = appModuleIntservService.list(queryWrapper);
        for (AppModuleIntserv moduleIntserv : list) {
            AppIntserv serviceById = appIntservService.getById(moduleIntserv.getIntservId());
            if (serviceById != null) {
                moduleIntserv.setModuleName(serviceById.getName());
            }
        }
        return getDataTable(list);
    }

    /**
     * 增加综合服务
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppModuleIntserv moduleIntserv) {
        moduleIntserv.setCreateTime(new Date());
        appModuleIntservService.save(moduleIntserv);
        return AjaxResult.success();
    }

    /**
     * 编辑综合服务
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleIntserv moduleIntserv) {
        appModuleIntservService.updateById(moduleIntserv);
        return AjaxResult.success();
    }

    /**
     * 删除综合服务
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleIntservService.removeById(id);
        return AjaxResult.success();
    }


}
