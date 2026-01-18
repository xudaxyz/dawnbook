package com.dawnbook.xxd.constant;

import lombok.Getter;

/**
 * 举报原因枚举
 */
@Getter
public enum ReportReasonEnum {


    VIOLATION(0, "违规内容"),

    SPAM(1, "广告垃圾"),

    SENSITIVE(2, "政治敏感"),

    PLAGIARISM(3, "抄袭侵权"),

    FRAUD(4, "诈骗信息"),

    OTHER(5, "其他");

    private final Integer code;

    private final String desc;

    ReportReasonEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据代码获取枚举
     * @param code 代码
     * @return 枚举
     */
    public static ReportReasonEnum getByCode(Integer code) {
        for (ReportReasonEnum reason : values()) {
            if (reason.code.equals(code)) {
                return reason;
            }
        }
        return null;
    }

}
