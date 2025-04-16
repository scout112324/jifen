package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ExamineStatusEnum;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppModuleHouse;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.HouseRes;
import com.lion.system.mapper.AppModuleHouseMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 房屋转让 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Service
public class AppModuleHouseServiceImpl extends ServiceImpl<AppModuleHouseMapper, AppModuleHouse> implements IAppModuleHouseService {

    @Resource
    private AppModuleHouseMapper appModuleHouseMapper;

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
     * 房屋转让
     */
    @Override
    public List<HouseRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleHouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("examine_status", ExamineStatusEnum.passed.getCode());
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search);
        }
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleHouse> moduleHouses;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            moduleHouses = appModuleHouseMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleHouses = appModuleHouseMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.house.getCode());
        } else if (selectType.equals(2)) {
            moduleHouses = appModuleHouseMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.house.getCode());
        } else {
            queryWrapper = new QueryWrapper<>();
            if (StringUtils.isNotEmpty(search)) {
                queryWrapper.like("content", search);
            }
            queryWrapper.orderByDesc("create_time");
            queryWrapper.eq("user_id", userByOpenId.getId());
            moduleHouses = appModuleHouseMapper.selectList(queryWrapper);
        }
        // 返回的数据
        List<HouseRes> res = new ArrayList<>();

        for (AppModuleHouse moduleHouse : moduleHouses) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleHouse.getUserId());
            HouseRes build = HouseRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .starCount(appStarService.starCount(ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.house.getCode(), moduleHouse.getId()))
                    .id(moduleHouse.getId())
                    .nickname(userByUserId.getNickname())
                    .phone(moduleHouse.getPhone())
                    .photo(userByUserId.getPhoto())
                    .place(moduleHouse.getPlace())
                    .content(moduleHouse.getContent())
                    .picture(moduleHouse.getPicture())
                    .detailsPlace(moduleHouse.getDetailsPlace())
                    .price(moduleHouse.getPrice())
                    .build();
            res.add(build);
        }
        return res;
    }
}
