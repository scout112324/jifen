package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.*;
import com.lion.system.domain.*;
import com.lion.system.domain.res.HomeUnusedRes;
import com.lion.system.mapper.AppModuleUnusedMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 闲置物品 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
@Service
public class AppModuleUnusedServiceImpl extends ServiceImpl<AppModuleUnusedMapper, AppModuleUnused> implements IAppModuleUnusedService {

    @Resource
    private AppModuleUnusedMapper appModuleUnusedMapper;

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
    private IAppModuleJobService appModuleJobService;

    @Resource
    private IAppModuleHouseService appModuleHouseService;

    @Resource
    private IAppModuleFindService appModuleFindService;

    @Resource
    private IAppModuleActivityService appModuleActivityService;

    @Resource
    private IAppModuleBigService appModuleBigService;

    @Resource
    private IAppOrderService appOrderService;

    /**
     * 生活圈
     * isShow 是否首页
     */
    @Override
    public List<HomeUnusedRes> homeList(String openId, String search, Integer pageNum, Integer pageSize, boolean isShow, Integer selectType, boolean free) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询出展示的并且状态为在售的商品
        QueryWrapper<AppModuleUnused> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", GoodsStatusEnum.NORMAL.getCode());
        queryWrapper.eq("examine_status", ExamineStatusEnum.passed.getCode());
        if (free) {
            queryWrapper.eq("price", 0);
        }
        if (isShow) {
            queryWrapper.eq("is_show", IsShowEnum.SHOW.getCode());
            // 生活圈只查询用户附近的
            queryWrapper.like("place", userByOpenId.getPlace());
        }
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search);
        }
        queryWrapper.orderByDesc("create_time");
        if (!isShow) {
            PageHelper.startPage(pageNum, pageSize);
        }
        List<AppModuleUnused> appModuleUnused;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            appModuleUnused = appModuleUnusedMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            appModuleUnused = appModuleUnusedMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.unused.getCode());
        } else if (selectType.equals(2)) {
            appModuleUnused = appModuleUnusedMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.unused.getCode());
        } else {
            queryWrapper = new QueryWrapper<>();
            if (StringUtils.isNotEmpty(search)) {
                queryWrapper.like("content", search);
            }
            queryWrapper.orderByDesc("create_time");
            queryWrapper.eq("user_id", userByOpenId.getId());
            queryWrapper.ne("status", GoodsStatusEnum.DELETE.getCode());
            appModuleUnused = appModuleUnusedMapper.selectList(queryWrapper);
        }
        // 返回的数据
        List<HomeUnusedRes> res = new ArrayList<>();
        for (AppModuleUnused item : appModuleUnused) {
            QueryWrapper<AppOrder> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("unused_id", item.getId());
            queryWrapper1.orderByDesc("create_time");
            queryWrapper1.last("LIMIT 1");
            AppOrder one = appOrderService.getOne(queryWrapper1);
            if (one == null) {
                item.setPayStatus(0);
            } else {
                item.setPayStatus(one.getPayStatus());
            }
        }
        for (AppModuleUnused moduleUnused : appModuleUnused) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleUnused.getUserId());
            HomeUnusedRes build = HomeUnusedRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .content(moduleUnused.getContent())
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .nickname(userByUserId.getNickname())
                    .photo(userByUserId.getPhoto())
                    .picture(moduleUnused.getPicture())
                    .place(moduleUnused.getPlace())
                    .price(moduleUnused.getPrice() / 100.0)
                    .realPrice(moduleUnused.getPrice() / 100.0)
                    .saleType(moduleUnused.getSaleType())
                    .phone(moduleUnused.getPhone())
                    .starCount(appStarService.starCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .id(moduleUnused.getId())
                    .userId(userByUserId.getId())
                    .payStatus(moduleUnused.getPayStatus())
                    .build();
            res.add(build);
        }
        if (isShow && res.size() == 0) {
            String place = userByOpenId.getPlace();
            if (StringUtils.isNotEmpty(place)) {
                String[] split = place.split(",");
                if (split.length == 3) {
                    userByOpenId.setPlace(split[0] + "," + split[1]);
                    appUserService.updateById(userByOpenId);
                    return this.homeList(openId, null, null, null, true, SelectTypeEnum.all.getCode(), false);
                }
                if (split.length == 2) {
                    userByOpenId.setPlace(split[0]);
                    appUserService.updateById(userByOpenId);
                    return this.homeList(openId, null, null, null, true, SelectTypeEnum.all.getCode(), false);
                }
            }
        }
        return res;
    }

    /**
     * 根据类型以及id查询出发布人的用户的id
     */
    @Override
    public Integer getUserId(Integer type, Integer moduleId) {
        if (type.equals(ModuleTypeEnum.unused.getCode())) {
            QueryWrapper<AppModuleUnused> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleUnused one = this.getOne(queryWrapper);
            return one.getUserId();
        }
        if (type.equals(ModuleTypeEnum.job.getCode())) {
            QueryWrapper<AppModuleJob> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleJob one = appModuleJobService.getOne(queryWrapper);
            return one.getUserId();
        }
        if (type.equals(ModuleTypeEnum.house.getCode())) {
            QueryWrapper<AppModuleHouse> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleHouse one = appModuleHouseService.getOne(queryWrapper);
            return one.getUserId();
        }
        if (type.equals(ModuleTypeEnum.find.getCode())) {
            QueryWrapper<AppModuleFind> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleFind one = appModuleFindService.getOne(queryWrapper);
            return one.getUserId();
        }
        if (type.equals(ModuleTypeEnum.activity.getCode())) {
            QueryWrapper<AppModuleActivity> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleActivity one = appModuleActivityService.getOne(queryWrapper);
            return one.getUserId();
        }
        if (type.equals(ModuleTypeEnum.big.getCode())) {
            QueryWrapper<AppModuleBig> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", moduleId);
            AppModuleBig one = appModuleBigService.getOne(queryWrapper);
            return one.getUserId();
        }
        return null;
    }


}
