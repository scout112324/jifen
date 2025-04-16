package com.lion.system.domain.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer allPublic;

    private Integer todayPublic;

    private Integer allUser;

    private Integer todayUser;

}
