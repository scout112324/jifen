package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.enums.OpenOrCloseStatus;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppModuleArticle;
import com.lion.system.domain.AppModuleCrowd;
import com.lion.system.domain.query.AppCrowdListQuery;
import com.lion.system.service.IAppModuleArticleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 文章管理
 */
@RestController
@RequestMapping("/web/article")
public class AppModuleArticleController extends BaseController {

    @Resource
    private IAppModuleArticleService appModuleArticleService;

    /**
     * 获取文章列表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppCrowdListQuery appCrowdListQuery) {
        startPage();
        QueryWrapper<AppModuleArticle> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appCrowdListQuery.getTitle())) {
            queryWrapper.like("title", appCrowdListQuery.getTitle());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppModuleArticle> list = appModuleArticleService.list(queryWrapper);
        return getDataTable(list);
    }

    /**
     * 增加文章
     */
    @RequestMapping("/add")
    public AjaxResult add(@RequestBody AppModuleArticle appModuleArticle) {
        appModuleArticle.setCreateTime(new Date());
        appModuleArticleService.save(appModuleArticle);
        return AjaxResult.success();
    }

    /**
     * 编辑文章
     */
    @RequestMapping("/update")
    public AjaxResult update(@RequestBody AppModuleArticle appModuleArticle) {
        appModuleArticleService.updateById(appModuleArticle);
        return AjaxResult.success();
    }

    /**
     * 删除文章
     */
    @RequestMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleArticleService.removeById(id);
        return AjaxResult.success();
    }

}
