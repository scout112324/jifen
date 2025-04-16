package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppNoticeTo;
import com.lion.system.service.IAppNoticeToService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/app/articleTo")
public class ArticleToController extends APPController {

    @Resource
    private IAppNoticeToService appNoticeToService;

    /**
     * 公告跳转的地址
     */
    @PostMapping("/select")
    public AjaxResult select() {
        AppNoticeTo byId = appNoticeToService.getById(1L);
        return success(byId);
    }

}
