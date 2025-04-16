package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppIcon;
import com.lion.system.service.IAppIconService;
import com.lion.web.controller.common.CommonController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/icon")
public class AppIconController extends BaseController {

    @Resource
    private IAppIconService appIconService;

    @Resource
    private CommonController commonController;

    /**
     * 获取icon列表
     */
    @GetMapping("/list")
    public AjaxResult list() {
        QueryWrapper<AppIcon> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("icon_sort");
        List<AppIcon> list = appIconService.list(queryWrapper);
        return AjaxResult.success(list);
    }

    /**
     * 增加icon
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppIcon appIcon) {
        appIconService.save(appIcon);
        return AjaxResult.success();
    }

    /**
     * 编辑icon
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppIcon appIcon) {
        appIconService.updateById(appIcon);
        return AjaxResult.success();
    }

    /**
     * 删除icon
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appIconService.removeById(id);
        return AjaxResult.success();
    }

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public AjaxResult uploadFile(MultipartFile file) {
        AjaxResult ajaxResult = commonController.uploadFile(file);
        if (ajaxResult.isSuccess()) {
            //return success("https://www.chataizs.cn/prod-api" + ajaxResult.get("fileName"));
            return success(ajaxResult);
        }
        return ajaxResult;
    }

    /**
     * 上传多个文件
     */
    @PostMapping("/uploadBatch")
    public AjaxResult uploadBatch(MultipartFile[] files) {
        List<AjaxResult> list = new ArrayList<>();
        for (MultipartFile file : files) {
            AjaxResult ajaxResult = commonController.uploadFile(file);
            list.add(ajaxResult);
        }
        return success(list);
    }

}
