package com.lion.common.enums;

/**
 * 用户状态
 * 
 * @author lion
 */
public enum OpenOrCloseStatus
{
    OK(0, "正常"), DISABLE(1, "停用");

    private final Integer code;
    private final String info;

    OpenOrCloseStatus(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
