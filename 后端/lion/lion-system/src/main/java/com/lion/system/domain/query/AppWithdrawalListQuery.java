package com.lion.system.domain.query;


import com.lion.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AppWithdrawalListQuery extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String nickname;

    private Integer userId;

    private Integer status;


}
