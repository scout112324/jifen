package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppAdvice;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppAdviceService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("/app/advice")
public class AdviceController extends APPController {

    @Resource
    private IAppAdviceService appAdviceService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 新增意见反馈
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppAdvice appAdvice) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 增加意见反馈
        appAdvice.setCreateTime(new Date());
        appAdvice.setUserId(userByOpenId.getId());
        // 插入意见反馈
        appAdviceService.save(appAdvice);
        return success();
    }

}
