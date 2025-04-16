package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppStar;
import com.lion.system.domain.AppSupport;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppStarService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("/app/star")
public class StarController extends APPController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppStarService appStarService;


    /**
     * 收藏
     */
    @GetMapping("/add")
    public AjaxResult add(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId) {
        String openId = getOpenId();
        // 获取用户信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 插入
        AppStar appStar = new AppStar();
        appStar.setType(type);
        appStar.setModuleId(moduleId);
        appStar.setUserId(userByOpenId.getId());
        appStar.setCreateTime(new Date());
        appStarService.save(appStar);
        return success();
    }

    /**
     * 取消收藏
     */
    @GetMapping("/cancel")
    public AjaxResult cancel(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId) {
        String openId = getOpenId();
        // 获取用户信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 删除
        QueryWrapper<AppStar> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        queryWrapper.eq("user_id", userByOpenId.getId());
        appStarService.remove(queryWrapper);
        return success();
    }

}
