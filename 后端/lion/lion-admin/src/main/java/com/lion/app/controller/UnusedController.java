package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.GoodsStatusEnum;
import com.lion.common.enums.OpenOrCloseStatus;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.HomeUnusedRes;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/app/unused")
public class UnusedController extends APPController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppCommonService appCommonService;

    /**
     * 增加闲置物品
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppModuleUnused appModuleUnused) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 处理数据
        appModuleUnused.setUserId(userByOpenId.getId());
        appModuleUnused.setPrice((int) (appModuleUnused.getRealPrice() * 100));
        appModuleUnused.setIsShow(OpenOrCloseStatus.DISABLE.getCode());
        appModuleUnused.setStatus(GoodsStatusEnum.NORMAL.getCode());
        appModuleUnused.setCreateTime(new Date());
        appCommonService.unusedExamine(appModuleUnused);
        appModuleUnusedService.save(appModuleUnused);
        return success();
    }

    /**
     * 判断闲置物品是否为自己
     */
    @GetMapping("/canBuy")
    public AjaxResult canBuy(@RequestParam(name = "id") Integer id) {
        AppModuleUnused byId = appModuleUnusedService.getById(id);
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        if (userByOpenId.getId().equals(byId.getUserId())) {
            return success(true);
        } else {
            return success(false);
        }
    }

    /**
     * 查询闲置物品
     */
    @GetMapping("/list")
    public AjaxResult add(@RequestParam(name = "search", required = false) String search,
                          @RequestParam(name = "pageNum", required = false) Integer pageNum,
                          @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<HomeUnusedRes> res = appModuleUnusedService.homeList(getOpenId(), search, pageNum, pageSize, false, SelectTypeEnum.all.getCode(), false);
        return success(res);
    }

    /**
     * 查询闲置物品
     */
    @GetMapping("/list/free")
    public AjaxResult free(@RequestParam(name = "search", required = false) String search,
                           @RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<HomeUnusedRes> res = appModuleUnusedService.homeList(getOpenId(), search, pageNum, pageSize, false, SelectTypeEnum.all.getCode(), true);
        return success(res);
    }

    /**
     * 编辑闲置物品
     */
    @PostMapping("/update")
    public AjaxResult update(@RequestBody AppModuleUnused appModuleActivity) {
        appCommonService.unusedExamine(appModuleActivity);
        appModuleActivity.setPrice((int) (appModuleActivity.getRealPrice() * 100));
        appModuleUnusedService.updateById(appModuleActivity);
        return success();
    }

    /**
     * 删除闲置物品
     */
    @GetMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        UpdateWrapper<AppModuleUnused> unusedUpdateWrapper = new UpdateWrapper<>();
        unusedUpdateWrapper.eq("id", id);
        unusedUpdateWrapper.set("status", GoodsStatusEnum.DELETE.getCode());
        appModuleUnusedService.update(unusedUpdateWrapper);
        return success();
    }

}
