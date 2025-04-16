package com.lion.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.util.StringUtil;
import com.lion.common.enums.LevelEnum;
import com.lion.common.utils.HttpRESTDataClient;
import com.lion.system.domain.AppComment;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.CommentChildrenListRes;
import com.lion.system.domain.res.CommentListRes;
import com.lion.system.domain.res.CommentListResDetails;
import com.lion.system.mapper.AppCommentMapper;
import com.lion.system.service.IAppCommentService;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 评论 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Service
@Slf4j
public class AppCommentServiceImpl extends ServiceImpl<AppCommentMapper, AppComment> implements IAppCommentService {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private AppCommentMapper appCommentMapper;

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Value("${wx.tokenUrl}")
    private String tokenUrl;

    @Value("${wx.appId}")
    private String appId;

    @Value("${wx.appSecret}")
    private String appSecret;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 增加评论
     *
     * @param openId   用户的openId
     * @param type     类型
     * @param moduleId 内容的id
     * @param content  回复的内容
     * @param level    评论等级
     * @param id       回复的评论的id
     */
    @Override
    public void addComment(String openId, Integer type, Integer moduleId, String content, Integer level, Integer id) {
        // 校验
        boolean b = this.checkText(content, openId);
        if (!b) {
            Assert.isTrue(false, "内容涉嫌违规,发布失败");
        }
        // 获取用户的信息
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 组装评论的基本信息
        AppComment appComment = new AppComment();
        appComment.setContent(content);
        appComment.setType(type);
        appComment.setModuleId(moduleId);
        appComment.setLevel(level);
        appComment.setUserId(userByOpenId.getId());
        // 如果是二级评论走下面的逻辑
        if (level.equals(LevelEnum.one.getCode())) {
            // 查询评论的详细信息
            AppComment appComment1 = appCommentMapper.selectById(id);
            if (appComment1.getLevel().equals(LevelEnum.one.getCode())) {
                // 设置评论的用户，只有当评论等级为one级时，才有
                appComment.setToUserId(appComment1.getUserId());
            }
            // 评论的评论都是一个父id
            if (appComment1.getParentId() != null) {
                appComment.setParentId(appComment1.getParentId());
            } else {
                // 如果是评论的zero评论，那么父id就是zero评论的id
                appComment.setParentId(id);
            }
        }
        appComment.setCreateTime(new Date());
        appCommentMapper.insert(appComment);
    }

    /**
     * 获取评论列表
     */
    @Override
    public CommentListRes commentList(Integer type, Integer moduleId, Integer pageNum, Integer pageSize) {
        // 判断改文章是哪个用户发布的
        Integer userId = appModuleUnusedService.getUserId(type, moduleId);
        // 评论的总数量
        QueryWrapper<AppComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        Long aLong = appCommentMapper.selectCount(queryWrapper);
        if (aLong == null || aLong.equals(0L)) {
            return new CommentListRes();
        }
        // 分页查询一级评论
        PageHelper.startPage(pageNum, pageSize);
        queryWrapper.eq("level", LevelEnum.zero.getCode());
        List<AppComment> appComments = appCommentMapper.selectList(queryWrapper);
        // 构造返回的数据
        CommentListRes res = new CommentListRes();
        res.setCount(aLong.intValue());
        List<CommentListResDetails> list = new ArrayList<>();

        for (AppComment appComment : appComments) {
            CommentListResDetails commentListResDetails = new CommentListResDetails();
            // 获取用户的信息
            AppUser userByUserId = appUserService.getUserByUserId(appComment.getUserId());
            // 获取子评论的数量
            QueryWrapper<AppComment> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("type", type);
            queryWrapper1.eq("module_id", moduleId);
            queryWrapper1.eq("parent_id", appComment.getId());
            Long aLong1 = appCommentMapper.selectCount(queryWrapper1);
            // 组装
            commentListResDetails.setContent(appComment.getContent());
            commentListResDetails.setCount(aLong1.intValue());
            commentListResDetails.setNickname(userByUserId.getNickname());
            commentListResDetails.setPhoto(userByUserId.getPhoto());
            commentListResDetails.setPlace(userByUserId.getPlace());
            commentListResDetails.setId(appComment.getId());
            if (appComment.getUserId().equals(userId)) {
                commentListResDetails.setSeller(true);
            }
            list.add(commentListResDetails);
        }
        res.setList(list);
        return res;
    }

    @Override
    public List<CommentChildrenListRes> commentChildrenList(Integer id, Integer pageNum, Integer pageSize) {
        // 获取文章是哪个用户发布的
        AppComment byId = appCommentMapper.selectById(id);
        Integer userId = appModuleUnusedService.getUserId(byId.getType(), byId.getModuleId());
        // 获取一级评论的所有二级评论
        QueryWrapper<AppComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        PageHelper.startPage(pageNum, pageSize);
        List<AppComment> appComments = appCommentMapper.selectList(queryWrapper);

        List<CommentChildrenListRes> res = new ArrayList<>();

        for (AppComment appComment : appComments) {
            AppUser userByUserId = appUserService.getUserByUserId(appComment.getUserId());

            CommentChildrenListRes commentChildrenListRes = new CommentChildrenListRes();
            commentChildrenListRes.setPhoto(userByUserId.getPhoto());
            commentChildrenListRes.setNickname(userByUserId.getNickname());
            commentChildrenListRes.setContent(appComment.getContent());
            commentChildrenListRes.setId(appComment.getId());
            if (appComment.getToUserId() != null) {
                AppUser userByUserId1 = appUserService.getUserByUserId(appComment.getToUserId());
                commentChildrenListRes.setToUsername(userByUserId1.getNickname());
            }
            if (appComment.getUserId().equals(userId)) {
                commentChildrenListRes.setSeller(true);
            }
            res.add(commentChildrenListRes);
        }
        return res;
    }

    /**
     * 评论的数量
     */
    @Override
    public int commentCount(Integer type, Integer moduleId) {
        QueryWrapper<AppComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        queryWrapper.eq("module_id", moduleId);
        Long aLong = appCommentMapper.selectCount(queryWrapper);
        return aLong == null ? 0 : aLong.intValue();
    }

    /**
     * 文本校验
     */
    public boolean checkText(String content, String openId) {
        if (StringUtils.isEmpty(openId)) {
            return false;
        }
        try {
            String s = HttpRESTDataClient.msg_sec_check(openId, content, getAccessToken());
            log.info("安全校验返回的内容：{}", s);
            JSONObject jsonObject = JSONObject.parseObject(s);
            // 获取result对象
            JSONObject result = jsonObject.getJSONObject("result");
            // 从result对象中获取suggest值
            String suggest = result.getString("suggest");
            return suggest.equals("pass");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取accessToken
     */
    public String getAccessToken() {
        String accessTokenKey = "wx_access_token";
        String url = String.format(tokenUrl, appId, appSecret);
        String token = "";
        token = redisTemplate.opsForValue().get(accessTokenKey);
        if (token == null || StringUtil.isEmpty(token)) {
            try {
                String response = HttpRESTDataClient.requestGet(url);
                JSONObject json = JSONObject.parse(response);
                if (!json.containsKey("errcode")) {
                    redisTemplate.opsForValue().set(accessTokenKey, json.get("access_token").toString(), 7200, TimeUnit.SECONDS);
                    token = (String) json.get("access_token");
                } else {
                    log.error("获取微信accessToken出错：" + json.get("errmsg"));
                }
            } catch (Exception e) {
                log.error("获取微信accessToken异常：" + e.getMessage());
            }
        }

        return token;
    }

}
