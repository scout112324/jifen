package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppModuleJob;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.JobRes;
import com.lion.system.mapper.AppModuleJobMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 兼职 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Service
public class AppModuleJobServiceImpl extends ServiceImpl<AppModuleJobMapper, AppModuleJob> implements IAppModuleJobService {

    @Resource
    private AppModuleJobMapper appModuleJobMapper;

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

    /**
     * 获取兼职列表
     * selectType查询类型，0全部、1点赞的、2收藏的
     */
    @Override
    public List<JobRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleJob> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("title", search);
        }
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleJob> moduleJobs;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            moduleJobs = appModuleJobMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleJobs = appModuleJobMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.job.getCode());
        } else if (selectType.equals(2)) {
            moduleJobs = appModuleJobMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.job.getCode());
        } else {
            queryWrapper.eq("user_id", userByOpenId.getId());
            moduleJobs = appModuleJobMapper.selectList(queryWrapper);
        }
        // 返回的数据
        List<JobRes> res = new ArrayList<>();

        for (AppModuleJob moduleJob : moduleJobs) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleJob.getUserId());
            JobRes build = JobRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .starCount(appStarService.starCount(ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.job.getCode(), moduleJob.getId()))
                    .detailsPlace(moduleJob.getDetailsPlace())
                    .id(moduleJob.getId())
                    .jobContent(moduleJob.getJobContent())
                    .label(moduleJob.getLabel())
                    .needContent(moduleJob.getNeedContent())
                    .nickname(userByUserId != null ? userByUserId.getNickname() : "")
                    .phone(moduleJob.getPhone())
                    .photo(userByUserId != null ? userByUserId.getPhoto() : "")
                    .place(moduleJob.getPlace())
                    .price(moduleJob.getPrice())
                    .priceContent(moduleJob.getPriceContent())
                    .timeContent(moduleJob.getTimeContent())
                    .title(moduleJob.getTitle())
                    .wx(moduleJob.getWx())
                    .build();
            res.add(build);
        }
        return res;
    }
}
