package com.lion.system.service;

import com.lion.system.domain.res.ActivityRes;

import java.util.List;

public interface IMyService {

    Object getStartList(Integer type, Integer pageNum, Integer pageSize, String openId);

    Object getSupportList(Integer type, Integer pageNum, Integer pageSize, String openId);

    List<ActivityRes> activityList(String search, Integer isStart, Integer pageNum, Integer pageSize, String openId);

    Object myPublic(String search, Integer type, Integer pageNum, Integer pageSize, String openId);

    Object order(String search, Integer type, Integer pageNum, Integer pageSize, String openId);
}
