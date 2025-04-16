package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ExamineStatusEnum;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppModuleFind;
import com.lion.system.domain.AppModuleJob;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.FindRes;
import com.lion.system.domain.res.JobRes;
import com.lion.system.mapper.AppModuleFindMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 寻人寻物 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Service
public class AppModuleFindServiceImpl extends ServiceImpl<AppModuleFindMapper, AppModuleFind> implements IAppModuleFindService {

    @Resource
    private AppModuleFindMapper appModuleFindMapper;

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
     * 查询寻人寻物列表
     */
    @Override
    public List<FindRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleFind> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search);
        }
        queryWrapper.orderByDesc("create_time");
        queryWrapper.eq("examine_status", ExamineStatusEnum.passed.getCode());
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleFind> moduleFinds;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            moduleFinds = appModuleFindMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleFinds = appModuleFindMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.find.getCode());
        } else if (selectType.equals(2))  {
            moduleFinds = appModuleFindMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.find.getCode());
        } else {
            queryWrapper = new QueryWrapper<>();
            if (StringUtils.isNotEmpty(search)) {
                queryWrapper.like("content", search);
            }
            queryWrapper.orderByDesc("create_time");
            queryWrapper.eq("user_id", userByOpenId.getId());
            moduleFinds = appModuleFindMapper.selectList(queryWrapper);
        }
        // 返回的数据
        List<FindRes> res = new ArrayList<>();

        for (AppModuleFind appModuleFind : moduleFinds) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(appModuleFind.getUserId());
            FindRes build = FindRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .starCount(appStarService.starCount(ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.find.getCode(), appModuleFind.getId()))
                    .id(appModuleFind.getId())
                    .nickname(userByUserId.getNickname())
                    .phone(appModuleFind.getPhone())
                    .photo(userByUserId.getPhoto())
                    .place(appModuleFind.getPlace())
                    .content(appModuleFind.getContent())
                    .picture(appModuleFind.getPicture())
                    .build();
            res.add(build);
        }
        return res;
    }
}
