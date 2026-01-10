package com.dawnbook.xxd.common;

import lombok.Getter;

/**
 * 响应码枚举类
 */
@Getter
public enum ResponseCode {
    // 成功相关
    SUCCESS(200, "操作成功"),
    LOGOUT_SUCCESS(201, "登出成功"),

    // 客户端错误相关
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    USER_UNAUTHORIZED(406, "用户未登录"),

    // 服务器错误相关
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // 基础业务错误相关
    BUSINESS_ERROR(1001, "业务处理失败"),
    DATA_VALIDATION_ERROR(1002, "数据验证失败"),
    INVALID_TOKEN(1003, "无效的token"),
    MISSING_TOKEN(1004, "缺少token"),
    CAPTCHA_ERROR(1005, "验证码错误"),
    ILLEGAL_ARGUMENT(1006, "非法参数"),
    WRONG_ARGUMENT(1007, "参数错误"),
    STATUS_INVALID(1008, "状态参数错误"),

    // 用户相关错误
    USER_NOT_FOUND(2001, "用户不存在"),
    USERNAME_EXIST(2002, "用户名已存在"),
    LOGIN_FAILED(2003, "登录失败, 用户名或密码错误"),
    REGISTER_FAILED(2004, "注册失败"),
    USER_CREATE_FAILED(2005, "用户创建失败"),
    USER_UPDATE_FAILED(2006, "用户更新失败"),
    USER_DELETE_FAILED(2007, "用户删除失败"),
    CANNOT_DELETE_CURRENT_USER(2008, "无法删除当前用户"),
    CANNOT_FOLLOW_YOURSELF(2009, "无法关注自己"),
    USERNAME_EMPTY(2010, "用户名不能为空"),
    AUTH_USER_FAILED(2011, "认证用户失败"),
    PASSWORD_EMPTY(2012, "密码不能为空"),
    NICKNAME_EMPTY(2013, "昵称不能为空"),
    REGISTER_TYPE_EMPTY(2014, "注册类型不能为空"),
    REGISTER_TYPE_NOT_SUPPORTED(2015, "不支持的注册类型"),
    EMAIL_EMPTY(2016, "邮箱不能为空"),
    EMAIL_EXIST(2017, "邮箱已存在"),
    EMAIL_FORMAT_ERROR(2018, "邮箱格式不正确"),
    PASSWORD_INCORRECT(2019, "旧密码不正确"),
    PASSWORD_FORMAT_ERROR(2020, "新密码格式错误"),
    PASSWORD_NOT_MATCH(2021, "两次密码不一致"),
    CANNOT_MODIFY_OWN_ROLE(2022, "无法修改自己的角色"),
    CANNOT_MODIFY_USER_ROLE(2023, "无法修改用户角色"),
    CANNOT_DISABLE_OWN_ACCOUNT(2024, "无法禁用自己的账号"),
    INVALID_ROLE(2025, "无效的角色"),
    INVALID_STATUS(2026, "无效的状态"),
    CANNOT_RESET_OWN_PASSWORD(2027, "请在后台个人中心重置自己的密码"),
    RESET_PASSWORD_SUCCESS(2028, "重置密码成功, 新密码为'{}'"),

    // 文章相关错误
    ARTICLE_NOT_FOUND(3001, "文章不存在"),
    ARTICLE_CREATE_FAILED(3002, "文章创建失败"),
    ARTICLE_UPDATE_FAILED(3003, "文章更新失败"),
    ARTICLE_DELETE_FAILED(3004, "文章删除失败"),
    ARTICLE_ID_EMPTY(3005, "文章ID不能为空"),
    RELATED_ARTICLE_NOT_FOUND(3006, "相关文章不存在"),
    ARTICLE_TOP_SET_FAILED(3007, "文章置顶失败"),
    ARTICLE_REPORT_FAILED(3008, "举报文章失败"),
    ARTICLE_RESTORE_FAILED(3009, "文章恢复失败"),
    ARTICLE_DETAIL_GET_FAILED(3010, "获取文章详情失败"),
    ARTICLE_COMMENTS_GET_FAILED(3011, "获取文章评论失败"),
    ARTICLE_LIST_GET_FAILED(3012, "查询文章列表失败"),
    ARTICLE_COUNT_FAILED(3013, "统计文章数量失败"),
    QUERY_CONDITION_EMPTY(3014, "查询条件不能为空"),
    ARTICLE_AUDIT_FAILED(3015, "文章审核失败" ),

    // 评论相关错误
    COMMENT_NOT_FOUND(4001, "评论不存在"),
    COMMENT_CREATE_FAILED(4002, "评论创建失败"),
    COMMENT_DELETE_FAILED(4003, "评论删除失败"),
    COMMENT_UPDATE_FAILED(4004, "评论更新失败"),
    COMMENT_LIKE_FAILED(4005, "评论点赞失败"),
    COMMENT_DELETE_FORBIDDEN(4006, "禁止删除该评论"),
    COMMENT_UPDATE_FORBIDDEN(4007, "禁止更新该评论"),
    COMMENT_APPROVE_FAILED(4008, "评论审核失败"),
    COMMENT_DELETED_SUCCESS(4009, "成功删除'{}'条评论"),

    // 分类相关错误
    CATEGORY_NOT_FOUND(5001, "分类不存在"),
    CATEGORY_CREATE_FAILED(5002, "分类创建失败"),
    CATEGORY_UPDATE_FAILED(5003, "分类更新失败"),
    CATEGORY_DELETE_FAILED(5004, "分类删除失败"),

    // 标签相关错误
    TAG_NOT_FOUND(6001, "标签不存在"),
    TAG_CREATE_FAILED(6002, "标签创建失败"),
    TAG_UPDATE_FAILED(6003, "标签更新失败"),
    TAG_STATUS_UPDATE_FAILED(6004, "标签状态切换失败"),
    TAG_DELETE_FAILED(6005, "标签删除失败"),
    TAG_RELATED_FAILED(6006, "标签关联失败"),
    TAG_MORE_THAN_TEN(6007, "文章标签不能超过10个"),
    TAG_IS_DELETED(6008, "标签已删除"),
    TAG_DISABLED(6009, "标签 '{}' 已被禁用,无法创建"),
    TAG_EXISTED(6010, "标签 '{}' 已存在"),

    // 文件相关错误
    FILE_EMPTY(7001, "文件为空"),
    FILE_TOO_LARGE(7002, "文件过大"),
    FILE_TYPE_NOT_ALLOWED(7003, "文件类型不允许"),
    FILE_UPLOAD_FAILED(7004, "文件上传失败"),
    FILE_URL_FAILED(7005, "获取文件URL失败"),
    FILE_DELETE_FAILED(7006, "文件删除失败"),

    // 通知相关错误
    NOTIFICATION_NOT_FOUND(8001, "通知不存在"),
    NOTIFICATION_CREATE_FAILED(8002, "通知创建失败"),
    NOTIFICATION_UPDATE_FAILED(8003, "通知更新失败"),
    NOTIFICATION_MARK_READ_SUCCESS(8004, "标记已读成功"),
    NOTIFICATION_DELETE_SUCCESS(8005, "删除通知成功"),

    // 关注相关错误
    FOLLOW_FAILED(9001, "关注失败"),
    UNFOLLOW_FAILED(9002, "取消关注失败"),
    FOLLOW_SELF_ERROR(9003, "不能关注自己"),

    // 点赞相关错误
    LIKE_FAILED(10001, "点赞失败"),
    UNLIKE_FAILED(10002, "取消点赞失败"),
    LIKE_SUCCESS(10003, "点赞成功"),
    LIKE_ALREADY_EXIST(10004, "您已点赞该文章"),
    UNLIKE_SUCCESS(10005, "取消点赞成功"),
    LIKE_NOT_YET(10006, "您尚未点赞该文章"),

    // 收藏相关错误
    COLLECTION_FAILED(11001, "收藏失败"),
    CANCEL_COLLECTION_FAILED(11002, "取消收藏失败"),
    COLLECTION_NOT_FOUND(11003, "收藏不存在"),
    COLLECTION_SUCCESS(11004, "收藏成功"),
    COLLECTION_ALREADY_EXIST(11005, "您已收藏该文章"),
    CANCEL_COLLECTION_SUCCESS(11006, "取消收藏成功"),
    COLLECTION_NOT_YET(11007, "您尚未收藏该文章"),

    // 转发相关错误
    SHARE_SUCCESS(12001, "转发成功"),
    SHARED_ALREADY(12002, "您已转发该文章"),
    SHARED_CANCEL_SUCCESS(12003, "取消转发成功"),
    SHARED_NOT_YET(12004, "您尚未转发该文章"),

    // 搜索相关错误
    SEARCH_FAILED(13001, "搜索失败"),
    SEARCH_KEYWORD_EMPTY(13002, "搜索关键词不能为空"),

    // 私信相关错误
    MESSAGE_SEND_FAILED(14001, "消息发送失败"),
    MESSAGE_MARK_READ_FAILED(14002, "消息标记已读失败"),
    MESSAGE_DELETE_FAILED(14003, "消息删除失败"),

    // 举报相关错误
    REPORT_SUCCESS(15001, "举报提交成功, 我们会尽快处理"),
    REPORT_FAILED(15002, "举报失败, 请稍后再试"),

    ;

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 直接使用String替换，避免MessageFormat的单引号问题
     * 示例: TAG_EXISTED.format("Vue") -> "标签 'Vue' 已存在"
     */
    public String format(String message, Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        StringBuilder result = new StringBuilder(message);
        int argIndex = 0;
        int position;

        while (argIndex < args.length && (position = result.indexOf("{}")) != -1) {
            result.replace(position, position + 2, args[argIndex] != null ? args[argIndex].toString() : "null");
            argIndex++;
        }

        return result.toString();
    }

}