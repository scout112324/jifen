package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.OpenOrCloseStatus;
import com.lion.system.domain.AppNotice;
import com.lion.system.domain.AppNoticeTo;
import com.lion.system.domain.query.AppNoticeListQuery;
import com.lion.system.service.IAppNoticeService;
import com.lion.system.service.IAppNoticeToService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/noticeTo")
public class AppNoticeToController extends BaseController {

    @Resource
    private IAppNoticeToService appNoticeToService;

    /**
     * 编辑公告跳转地址
     */
    @RequestMapping("/update")
    public AjaxResult add(@RequestBody AppNoticeTo appNotice) {
        appNotice.setId(1);
        appNoticeToService.updateById(appNotice);
        return AjaxResult.success();
    }

    /**
     * 查询公告
     */
    @RequestMapping("/select")
    public AjaxResult select() {
        AppNoticeTo byId = appNoticeToService.getById(1);
        return AjaxResult.success(byId);
    }

}
