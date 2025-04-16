package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppIntserv;
import com.lion.system.service.IAppIntservService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/intserv")
public class AppIntservController extends BaseController {

    @Resource
    private IAppIntservService appIntservService;

    /**
     * 获取综合服务icon列表
     */
    @GetMapping("/list")
    public AjaxResult list() {
        QueryWrapper<AppIntserv> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("icon_sort");
        List<AppIntserv> list = appIntservService.list(queryWrapper);
        return AjaxResult.success(list);
    }

    /**
     * 增加综合服务icon
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppIntserv appIcon) {
        appIntservService.save(appIcon);
        return AjaxResult.success();
    }

    /**
     * 编辑综合服务icon
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppIntserv appIcon) {
        appIntservService.updateById(appIcon);
        return AjaxResult.success();
    }

    /**
     * 删除综合服务icon
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appIntservService.removeById(id);
        return AjaxResult.success();
    }

}
