package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.system.domain.AppModuleArticle;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ArticleRes;
import com.lion.system.mapper.AppModuleArticleMapper;
import com.lion.system.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 咨询 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-25
 */
@Service
public class AppModuleArticleServiceImpl extends ServiceImpl<AppModuleArticleMapper, AppModuleArticle> implements IAppModuleArticleService {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private AppModuleArticleMapper appModuleArticleMapper;

    @Resource
    private IAppStarService appStarService;

    @Resource
    private IAppSupportService appSupportService;

    @Resource
    private IAppCommentService appCommentService;

    @Resource
    private IAppGiveService appGiveService;

    /**
     * 获取咨询列表
     */
    @Override
    public List<ArticleRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType) {
        // 查询用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询
        QueryWrapper<AppModuleArticle> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotEmpty(search)) {
            queryWrapper.like("title", search);
        }
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppModuleArticle> moduleArticles;
        if (selectType.equals(0)) {
            moduleArticles = appModuleArticleMapper.selectList(queryWrapper);
        } else if (selectType.equals(1)) {
            moduleArticles = appModuleArticleMapper.getStarList(userByOpenId.getId(), ModuleTypeEnum.article.getCode());
        } else {
            moduleArticles = appModuleArticleMapper.getSupportList(userByOpenId.getId(), ModuleTypeEnum.article.getCode());
        }
        // 返回的数据
        List<ArticleRes> res = new ArrayList<>();

        for (AppModuleArticle article : moduleArticles) {
            ArticleRes build = ArticleRes.builder()
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.article.getCode(), article.getId()))
                    .content(article.getContent())
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.article.getCode(), article.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.article.getCode(), article.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.article.getCode(), article.getId()))
                    .picture(article.getPicture())
                    .starCount(appStarService.starCount(ModuleTypeEnum.article.getCode(), article.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.article.getCode(), article.getId()))
                    .id(article.getId())
                    .title(article.getTitle())
                    .build();
            res.add(build);
        }
        return res;
    }
}
