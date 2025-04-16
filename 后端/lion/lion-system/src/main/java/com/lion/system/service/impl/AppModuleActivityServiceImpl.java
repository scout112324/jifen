package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ExamineStatusEnum;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppActivityEntry;
import com.lion.system.domain.AppModuleActivity;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ActivityRes;
import com.lion.system.mapper.AppModuleActivityMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 报名活动 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Service
public class AppModuleActivityServiceImpl extends ServiceImpl<AppModuleActivityMapper, AppModuleActivity> implements IAppModuleActivityService {

    @Resource
    private AppModuleActivityMapper appModuleActivityMapper;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppStarService appStarService;

    @Resource
    private IAppSupportService appSupportService;

    @Resource
    private IAppCommentService appCommentService;

    @Resource
    private IAppGiveService appGiveService;

    @Resource
    private IAppActivityEntryService appActivityEntryService;

    /**
     * 获取活动列表
     */
    @Override
    public List<ActivityRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleActivity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("examine_status", ExamineStatusEnum.passed.getCode());
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search).or().like("title", search);
        }
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleActivity> moduleActivities;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            moduleActivities = appModuleActivityMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleActivities = appModuleActivityMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.activity.getCode());
        } else if (selectType.equals(2)) {
            moduleActivities = appModuleActivityMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.activity.getCode());
        } else if (selectType.equals(3)) {
            queryWrapper = new QueryWrapper<>();
            if (StringUtils.isNotEmpty(search)) {
                queryWrapper.like("content", search);
            }
            queryWrapper.orderByDesc("create_time");
            queryWrapper.eq("user_id", userByOpenId.getId());
            moduleActivities = appModuleActivityMapper.selectList(queryWrapper);
        } else {
            String[] split = search.split("&");
            Date date = new Date();
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String string = df.format(date);
            moduleActivities = appModuleActivityMapper.getActivityList(userByOpenId.getId(), Integer.parseInt(split[1]), split[0], string);
        }
        // 返回的数据
        List<ActivityRes> res = new ArrayList<>();
        for (AppModuleActivity moduleActivity : moduleActivities) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleActivity.getUserId());
            // 查询报名人数
            QueryWrapper<AppActivityEntry> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("activity_id", moduleActivity.getId());
            long count = appActivityEntryService.count(queryWrapper1);

            // 查询该活动用户报名了吗
            QueryWrapper<AppActivityEntry> queryWrapper2 = new QueryWrapper<>();
            queryWrapper2.eq("user_id", userByOpenId.getId());
            queryWrapper2.eq("activity_id", moduleActivity.getId());
            long count1 = appActivityEntryService.count(queryWrapper2);
            ActivityRes build = ActivityRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .starCount(appStarService.starCount(ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.activity.getCode(), moduleActivity.getId()))
                    .id(moduleActivity.getId())
                    .nickname(userByUserId.getNickname())
                    .photo(userByUserId.getPhoto())
                    .place(moduleActivity.getPlace())
                    .content(moduleActivity.getContent())
                    .picture(moduleActivity.getPicture())
                    .detailsPlace(moduleActivity.getDetailsPlace())
                    .endTime(moduleActivity.getEndTime())
                    .limitPeople(moduleActivity.getLimitPeople())
                    .startTime(moduleActivity.getStartTime())
                    .title(moduleActivity.getTitle())
                    .hasPeople((int) count)
                    .entry(count1 > 0)
                    .build();
            res.add(build);
        }
        return res;
    }
}
