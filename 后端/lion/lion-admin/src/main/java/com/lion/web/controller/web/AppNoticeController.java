package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.OpenOrCloseStatus;
import com.lion.common.enums.UserStatus;
import com.lion.system.domain.AppIcon;
import com.lion.system.domain.AppNotice;
import com.lion.system.domain.query.AppNoticeListQuery;
import com.lion.system.service.IAppNoticeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/notice")
public class AppNoticeController extends BaseController {

    @Resource
    private IAppNoticeService appNoticeService;

    /**
     * 获取公告列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppNoticeListQuery appNoticeListQuery) {
        startPage();
        QueryWrapper<AppNotice> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        List<AppNotice> list = appNoticeService.list(queryWrapper);
        return getDataTable(list);
    }

    /**
     * 增加公告列表
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppNotice appNotice) {
        appNotice.setCreateTime(new Date());
        appNotice.setStatus(OpenOrCloseStatus.OK.getCode());
        appNoticeService.save(appNotice);
        return AjaxResult.success();
    }

    /**
     * 编辑公告列表
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppNotice appNotice) {
        appNoticeService.updateById(appNotice);
        return AjaxResult.success();
    }

    /**
     * 删除公告列表
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appNoticeService.removeById(id);
        return AjaxResult.success();
    }


}
