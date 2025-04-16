package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.res.ArticleRes;
import com.lion.system.service.IAppModuleArticleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/app/article")
public class ArticleController extends APPController {

    @Resource
    private IAppModuleArticleService appModuleArticleService;


    /**
     * 获取文章列表
     */
    @GetMapping("/list")
    public AjaxResult add(@RequestParam(name = "search", required = false) String search,
                          @RequestParam(name = "pageNum", required = false) Integer pageNum,
                          @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<ArticleRes> res = appModuleArticleService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

}
