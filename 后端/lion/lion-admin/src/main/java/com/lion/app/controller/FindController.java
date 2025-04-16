package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.FindRes;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.IAppModuleFindService;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/app/find")
public class FindController extends APPController {

    @Resource
    private IAppModuleFindService appModuleFindService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppCommonService appCommonService;

    /**
     * 查询寻人寻物列表
     */
    @GetMapping("/list")
    public AjaxResult add(@RequestParam(name = "search", required = false) String search,
                          @RequestParam(name = "pageNum", required = false) Integer pageNum,
                          @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<FindRes> res = appModuleFindService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

    /**
     * 增加寻人寻物
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppModuleFind appModuleFind) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 处理数据
        appModuleFind.setUserId(userByOpenId.getId());
        appModuleFind.setCreateTime(new Date());
        appCommonService.findExamine(appModuleFind);
        appModuleFindService.save(appModuleFind);
        return success();
    }

    /**
     * 编辑寻人寻物
     */
    @PostMapping("/update")
    public AjaxResult update(@RequestBody AppModuleFind appModuleActivity) {
        appCommonService.findExamine(appModuleActivity);
        appModuleFindService.updateById(appModuleActivity);
        return success();
    }

    /**
     * 删除寻人寻物
     */
    @GetMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleFindService.removeById(id);
        return success();
    }

}
