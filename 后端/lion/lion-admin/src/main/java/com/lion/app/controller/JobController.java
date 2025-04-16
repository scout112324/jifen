package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.res.JobRes;
import com.lion.system.service.IAppModuleJobService;
import com.lion.system.service.ISysConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/app/job")
public class JobController extends APPController {

    @Resource
    private IAppModuleJobService appModuleJobService;

    @Resource
    private ISysConfigService sysConfigService;

    /**
     * 查询兼职列表
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(name = "search", required = false) String search,
                           @RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<JobRes> res = appModuleJobService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

    /**
     * 查询管理员联系方式
     */
    @GetMapping("/concat")
    public AjaxResult concat() {
        String phone = sysConfigService.selectConfigByKey("admin.phone");
        String wx = sysConfigService.selectConfigByKey("admin.wx");
        Map<String, String> res = new HashMap<>();
        res.put("phone", phone);
        res.put("wx", wx);
        return success(res);
    }

}
