package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppModuleHouse;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.HouseRes;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.IAppModuleHouseService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/app/house")
public class HouseController extends APPController {

    @Resource
    private IAppModuleHouseService appModuleHouseService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppCommonService appCommonService;

    /**
     * 查询房屋转让
     */
    @GetMapping("/list")
    public AjaxResult add(@RequestParam(name = "search", required = false) String search,
                          @RequestParam(name = "pageNum", required = false) Integer pageNum,
                          @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<HouseRes> res = appModuleHouseService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

    /**
     * 增加房屋转让
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppModuleHouse appModuleHouse) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 处理数据
        appModuleHouse.setUserId(userByOpenId.getId());
        appModuleHouse.setCreateTime(new Date());
        appCommonService.houseExamine(appModuleHouse);
        appModuleHouseService.save(appModuleHouse);
        return success();
    }

    /**
     * 编辑房屋转让
     */
    @PostMapping("/update")
    public AjaxResult update(@RequestBody AppModuleHouse appModuleActivity) {
        appCommonService.houseExamine(appModuleActivity);
        appModuleHouseService.updateById(appModuleActivity);
        return success();
    }

    /**
     * 删除房屋转让
     */
    @GetMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleHouseService.removeById(id);
        return success();
    }

}
