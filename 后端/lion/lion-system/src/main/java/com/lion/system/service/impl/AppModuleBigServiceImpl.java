package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ExamineStatusEnum;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppModuleBig;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.BigRes;
import com.lion.system.mapper.AppModuleBigMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 大件清运 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Service
public class AppModuleBigServiceImpl extends ServiceImpl<AppModuleBigMapper, AppModuleBig> implements IAppModuleBigService {

    @Resource
    private AppModuleBigMapper appModuleBigMapper;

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

    @Override
    public List<BigRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleBig> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("content", search);
        }
        queryWrapper.orderByDesc("create_time");
        queryWrapper.eq("examine_status", ExamineStatusEnum.passed.getCode());
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleBig> moduleBigs;
        if (selectType.equals(0)) {
            queryWrapper.like("place", userByOpenId.getPlace());
            moduleBigs = appModuleBigMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleBigs = appModuleBigMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.big.getCode());
        } else if (selectType.equals(2)) {
            moduleBigs = appModuleBigMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.big.getCode());
        } else {
            queryWrapper = new QueryWrapper<>();
            if (StringUtils.isNotEmpty(search)) {
                queryWrapper.like("content", search);
            }
            queryWrapper.orderByDesc("create_time");
            queryWrapper.eq("user_id", userByOpenId.getId());
            moduleBigs = appModuleBigMapper.selectList(queryWrapper);
        }
        // 返回的数据
        List<BigRes> res = new ArrayList<>();

        for (AppModuleBig moduleBig : moduleBigs) {
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleBig.getUserId());
            BigRes build = BigRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .starCount(appStarService.starCount(ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.big.getCode(), moduleBig.getId()))
                    .id(moduleBig.getId())
                    .nickname(userByUserId.getNickname())
                    .phone(moduleBig.getPhone())
                    .photo(userByUserId.getPhoto())
                    .place(moduleBig.getPlace())
                    .content(moduleBig.getContent())
                    .picture(moduleBig.getPicture())
                    .detailsPlace(moduleBig.getDetailsPlace())
                    .goTime(moduleBig.getGoTime())
                    .price(moduleBig.getPrice())
                    .build();
            res.add(build);
        }
        return res;
    }
}
