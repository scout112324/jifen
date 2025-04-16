package com.lion.system.domain.query;


import com.lion.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AppUserListQuery extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String nickname;

    private Integer id;

    private String openId;

    private String place;

}
