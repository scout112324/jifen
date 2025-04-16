package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppAdvice;
import com.lion.system.domain.query.AppAdviceListQuery;
import com.lion.system.service.IAppAdviceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 意见反馈控制
 */
@RestController
@RequestMapping("/web/advice")
public class AppAdviceController extends BaseController {

    @Resource
    private IAppAdviceService appAdviceService;

    /**
     * 获取意见反馈列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppAdviceListQuery appAdviceListQuery) {
        startPage();
        QueryWrapper<AppAdvice> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appAdviceListQuery.getContent())) {
            queryWrapper.like("content", appAdviceListQuery.getContent());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppAdvice> list = appAdviceService.list(queryWrapper);
        return getDataTable(list);
    }

    /**
     * 删除意见反馈
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appAdviceService.removeById(id);
        return AjaxResult.success();
    }

}
