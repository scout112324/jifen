package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppGive;
import com.lion.system.service.IAppGiveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/app/give")
public class GiveController extends APPController {

    @Resource
    private IAppGiveService appGiveService;


    /**
     * 分享
     */
    @GetMapping("/add")
    public AjaxResult add(@RequestParam("type") Integer type, @RequestParam("moduleId") Integer moduleId) {
        // 增加分享的次数
        QueryWrapper<AppGive> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        AppGive one = appGiveService.getOne(queryWrapper);
        if (one != null) {
            one.setGiveCount(one.getGiveCount() + 1);
            appGiveService.updateById(one);
        }else {
            one = new AppGive();
            one.setType(type);
            one.setModuleId(moduleId);
            one.setGiveCount(1);
            appGiveService.save(one);
        }
        return success();
    }

}
