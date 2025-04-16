package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppStar;
import com.lion.system.domain.AppSupport;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppSupportService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("/app/support")
public class SupportController extends APPController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppSupportService appSupportService;


    /**
     * 点赞
     */
    @GetMapping("/add")
    public AjaxResult add(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId) {
        String openId = getOpenId();
        // 获取用户信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 插入
        AppSupport appSupport = new AppSupport();
        appSupport.setType(type);
        appSupport.setModuleId(moduleId);
        appSupport.setUserId(userByOpenId.getId());
        appSupport.setCreateTime(new Date());
        appSupportService.save(appSupport);
        return success();
    }

    /**
     * 取消点赞
     */
    @GetMapping("/cancel")
    public AjaxResult cancel(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId) {
        String openId = getOpenId();
        // 获取用户信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 删除
        QueryWrapper<AppSupport> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        queryWrapper.eq("user_id", userByOpenId.getId());
        appSupportService.remove(queryWrapper);
        return success();
    }

}
