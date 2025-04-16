package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.IsShowEnum;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.common.enums.UserStatus;
import com.lion.system.domain.*;
import com.lion.system.domain.res.HomeUnusedRes;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/app/home")
public class HomeController extends APPController {

    @Resource
    private IAppNoticeService appNoticeService;

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppModuleCrowdService appModuleCrowdService;

    @Resource
    private IAppIconService appIconService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppIntservService appIntservService;

    @Resource
    private IAppModuleIntservService appModuleIntservService;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private ISysConfigService sysConfigService;

    /**
     * 获取公告
     */
    @GetMapping("/getNotice")
    public AjaxResult getNotice() {
        QueryWrapper<AppNotice> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", UserStatus.OK.getCode());

        List<AppNotice> list = appNoticeService.list(queryWrapper);
        return AjaxResult.success(list);
    }

    /**
     * 闲置物品
     */
    @GetMapping("/getUnused")
    public AjaxResult getUnused() {
        String openId = getOpenId();
        List<HomeUnusedRes> homeUnusedRes = appModuleUnusedService.homeList(openId, null, null, null, true, SelectTypeEnum.all.getCode(), false);
        // 异步调用小程序用户活跃时间
        threadPoolTaskExecutor.execute(() -> {
            AppUser userByOpenId = appUserService.getUserByOpenId(openId);
            userByOpenId.setActivityTime(new Date());
            appUserService.updateById(userByOpenId);
        });
        return AjaxResult.success(homeUnusedRes);
    }

    /**
     * 附近社群
     */
    @GetMapping("/getCrowd")
    public AjaxResult getCrowd(@RequestParam("isShow") Boolean isShow) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询出展示的并且状态为在售的商品
        QueryWrapper<AppModuleCrowd> queryWrapper = new QueryWrapper<>();
        if (isShow) {
            queryWrapper.eq("is_show", IsShowEnum.SHOW.getCode());
        }
        // 只查询附近的
        queryWrapper.like("place", userByOpenId.getPlace());
        List<AppModuleCrowd> list = appModuleCrowdService.list(queryWrapper);

        if (isShow && list.size() == 0) {
            queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("is_show", IsShowEnum.SHOW.getCode());
            String place = userByOpenId.getPlace();
            if (StringUtils.isNotEmpty(place)) {
                String[] split = place.split(",");
                if (split.length == 3) {
                    queryWrapper.like("place", split[0] + "," + split[1]);
                    list = appModuleCrowdService.list(queryWrapper);
                    if (list.size() == 0) {
                        queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("is_show", IsShowEnum.SHOW.getCode());
                        queryWrapper.like("place", split[0]);
                        list = appModuleCrowdService.list(queryWrapper);
                    }
                }
                if (split.length == 2) {
                    queryWrapper.like("place", split[0]);
                    list = appModuleCrowdService.list(queryWrapper);
                }
            }
        }
        return AjaxResult.success(list);
    }

    /**
     * 获取tab
     */
    @GetMapping("/tab")
    public AjaxResult tab() {
        QueryWrapper<AppIcon> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("icon_sort");
        List<AppIcon> list = appIconService.list(queryWrapper);
        return success(list);
    }

    /**
     * 获取intserv
     */
    @GetMapping("/intserv")
    public AjaxResult intserv() {
        QueryWrapper<AppIntserv> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("icon_sort");
        List<AppIntserv> list = appIntservService.list(queryWrapper);
        return success(list);
    }

    /**
     * 获取intserv信息
     */
    @GetMapping("/intservInfo")
    public AjaxResult intservInfo(@RequestParam("id") Integer id, @RequestParam(name = "search", required = false) String search) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        QueryWrapper<AppModuleIntserv> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("intserv_id", id);
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search);
        }
        if (StringUtils.isNotEmpty(userByOpenId.getPlace())) {
            String[] split = userByOpenId.getPlace().split(",");
            String place = split[split.length - 1];
            queryWrapper.like("details_place", place);
        }
        List<AppModuleIntserv> list = appModuleIntservService.list(queryWrapper);
        return success(list);
    }

    /**
     * 查询首页跳转地址跟图片地址
     */
    @GetMapping("/url")
    public AjaxResult concat() {
        SysConfig sysConfig = sysConfigService.selectConfigById(10L);
        Map<String, String> res = new HashMap<>();
        res.put("picUrl", sysConfig.getConfigKey());
        res.put("url", sysConfig.getConfigValue());
        if (sysConfig.getConfigType().equals("Y")) {
            return success(res);
        }
        return success();
    }

}
