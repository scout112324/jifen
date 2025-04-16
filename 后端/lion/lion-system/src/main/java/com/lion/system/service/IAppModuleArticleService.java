package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppModuleArticle;
import com.lion.system.domain.res.ArticleRes;

import java.util.List;

/**
 * <p>
 * 咨询 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-25
 */
public interface IAppModuleArticleService extends IService<AppModuleArticle> {

    List<ArticleRes> list(String openId, String search, Integer pageNum, Integer pageSize, Integer selectType);
}
