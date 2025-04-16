package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.AppActivityEntry;
import com.lion.system.domain.AppModuleActivity;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.BigRes;
import com.lion.system.domain.res.FindRes;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.IAppModuleBigService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/app/big")
public class BigController extends APPController {

    @Resource
    private IAppModuleBigService appModuleBigService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppCommonService appCommonService;

    /**
     * 查询大件清运
     */
    @GetMapping("/list")
    public AjaxResult add(@RequestParam(name = "search", required = false) String search,
                          @RequestParam(name = "pageNum", required = false) Integer pageNum,
                          @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<BigRes> res = appModuleBigService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

    /**
     * 编辑大件
     */
    @PostMapping("/update")
    public AjaxResult update(@RequestBody AppModuleBig appModuleActivity) {
        appCommonService.bigExamine(appModuleActivity);
        appModuleBigService.updateById(appModuleActivity);
        return success();
    }

    /**
     * 删除大件
     */
    @GetMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleBigService.removeById(id);
        return success();
    }

    /**
     * 增加大件清运
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppModuleBig appModuleBig) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 处理数据
        appModuleBig.setUserId(userByOpenId.getId());
        appModuleBig.setCreateTime(new Date());
        appCommonService.bigExamine(appModuleBig);
        appModuleBigService.save(appModuleBig);
        return success();
    }

}
