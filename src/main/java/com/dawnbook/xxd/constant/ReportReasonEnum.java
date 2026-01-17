package com.dawnbook.xxd.constant;

import lombok.Getter;

/**
 * 举报原因枚举
 */
@Getter
public enum ReportReasonEnum {


    VIOLATION(0, "违规"),

    SPAM(1, "垃圾信息"),

    SENSITIVE(2, "敏感信息"),

    OTHER(3, "其他");

    private final Integer code;

    private final String desc;

    ReportReasonEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
