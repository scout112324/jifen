package com.lion.system.service;

import com.lion.system.domain.*;

public interface IAppCommonService {

    /**
     * 一下是各个模块的审核
     */
    void activityExamine(AppModuleActivity appModuleActivity);

    void bigExamine(AppModuleBig appModuleActivity);

    void findExamine(AppModuleFind appModuleActivity);

    void houseExamine(AppModuleHouse appModuleActivity);

    void unusedExamine(AppModuleUnused appModuleActivity);
}
