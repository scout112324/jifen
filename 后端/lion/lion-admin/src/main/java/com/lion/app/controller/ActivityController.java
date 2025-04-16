package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.system.domain.AppActivityEntry;
import com.lion.system.domain.AppModuleActivity;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ActivityRes;
import com.lion.system.service.IAppActivityEntryService;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.IAppModuleActivityService;
import com.lion.system.service.IAppUserService;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/app/activity")
public class ActivityController extends APPController {

    @Resource
    private IAppModuleActivityService appModuleActivityService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppCommonService appCommonService;

    @Resource
    private IAppActivityEntryService appActivityEntryService;

    /**
     * 查询同城活动
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(name = "search", required = false) String search,
                           @RequestParam(name = "pageNum", required = false) Integer pageNum,
                           @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<ActivityRes> res = appModuleActivityService.list(getOpenId(), search, pageNum, pageSize, SelectTypeEnum.all.getCode());
        return success(res);
    }

    /**
     * 增加同城活动
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppModuleActivity appModuleActivity) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 处理数据
        appModuleActivity.setUserId(userByOpenId.getId());
        appModuleActivity.setCreateTime(new Date());
        appCommonService.activityExamine(appModuleActivity);
        appModuleActivityService.save(appModuleActivity);
        return success();
    }

    /**
     * 编辑同城活动
     */
    @PostMapping("/update")
    public AjaxResult update(@RequestBody AppModuleActivity appModuleActivity) {
        appCommonService.activityExamine(appModuleActivity);
        appModuleActivityService.updateById(appModuleActivity);
        return success();
    }

    /**
     * 删除同城活动
     */
    @GetMapping("/delete")
    public AjaxResult delete(@RequestParam("id") Integer id) {
        appModuleActivityService.removeById(id);
        // 删除报名的信息
        QueryWrapper<AppActivityEntry> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", id);
        appActivityEntryService.remove(queryWrapper);
        return success();
    }

    /**
     * 报名同城活动
     */
    @GetMapping("/entry")
    @SneakyThrows
    public AjaxResult entry(@RequestParam("id") Integer id) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询报名情况
        QueryWrapper<AppActivityEntry> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userByOpenId.getId());
        queryWrapper.eq("activity_id", id);
        long count = appActivityEntryService.count(queryWrapper);
        if (count > 0) {
            return error("您已报名活动");
        }
        // 活动是否截止
        AppModuleActivity byId = appModuleActivityService.getById(id);
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Date date = df.parse(byId.getEndTime());
        if (date.before(new Date())) {
            return error("该活动已截止报名");
        }
        // 增加活动
        AppActivityEntry appActivityEntry = new AppActivityEntry();
        appActivityEntry.setUserId(userByOpenId.getId());
        appActivityEntry.setActivityId(id);
        appActivityEntryService.save(appActivityEntry);
        return success();
    }

    /**
     * 报名同城活动
     */
    @GetMapping("/cancelEntry")
    @SneakyThrows
    public AjaxResult cancelEntry(@RequestParam("id") Integer id) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 活动是否截止
        AppModuleActivity byId = appModuleActivityService.getById(id);
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Date date = df.parse(byId.getEndTime());
        if (date.before(new Date())) {
            return error("该活动已截止报名，不能取消报名");
        }
        // 查询报名情况
        QueryWrapper<AppActivityEntry> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userByOpenId.getId());
        queryWrapper.eq("activity_id", id);
        List<AppActivityEntry> list = appActivityEntryService.list(queryWrapper);
        if (list.size() > 0) {
            for (AppActivityEntry appActivityEntry : list) {
                appActivityEntryService.removeById(appActivityEntry.getId());
            }
        }
        return success();
    }

}
