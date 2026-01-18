package com.dawnbook.xxd.common;

import lombok.Getter;

/**
 * 响应码枚举类
 */
@Getter
public enum ResponseCode {

    // 基本
    SUCCESS("操作成功"),
    FAIL("操作失败"),
    UNKNOWN_ERROR("未知错误"),
    INTERNAL_SERVER_ERROR("服务器内部错误"),

    // 客户端错误相关
    BAD_REQUEST("请求参数错误"),
    UNAUTHORIZED("未授权访问"),
    FORBIDDEN("权限不足"),
    NOT_FOUND("资源不存在"),
    METHOD_NOT_ALLOWED("请求方法不允许"),
    USER_UNAUTHORIZED("用户未登录"),

    // 服务器错误相关
    SERVICE_UNAVAILABLE("服务不可用"),

    // 基础业务错误相关
    BUSINESS_ERROR("业务处理失败"),
    DATA_VALIDATION_ERROR("数据验证失败"),
    INVALID_TOKEN("无效的token"),
    MISSING_TOKEN("缺少token"),
    CAPTCHA_ERROR("验证码错误,请刷新验证码"),
    ILLEGAL_ARGUMENT("非法参数"),
    WRONG_ARGUMENT("参数错误"),
    STATUS_INVALID("状态参数错误"),

    // 用户相关错误
    USER_NOT_FOUND("用户不存在"),
    USERNAME_EXIST("用户名已存在"),
    LOGIN_FAILED("登录失败, 用户名或密码错误"),
    REGISTER_FAILED("注册失败"),
    USER_CREATE_FAILED("用户创建失败"),
    USER_UPDATE_FAILED("用户更新失败"),
    USER_DELETE_FAILED("用户删除失败"),
    CANNOT_DELETE_CURRENT_USER("无法删除当前用户"),
    CANNOT_FOLLOW_YOURSELF("无法关注自己"),
    USERNAME_EMPTY("用户名不能为空"),
    AUTH_USER_FAILED("认证用户失败"),
    PASSWORD_EMPTY("密码不能为空"),
    NICKNAME_EMPTY("昵称不能为空"),
    REGISTER_TYPE_EMPTY("注册类型不能为空"),
    REGISTER_TYPE_NOT_SUPPORTED("不支持的注册类型"),
    EMAIL_EMPTY("邮箱不能为空"),
    EMAIL_EXIST("邮箱已存在"),
    EMAIL_FORMAT_ERROR("邮箱格式不正确"),
    PASSWORD_INCORRECT("旧密码不正确"),
    PASSWORD_FORMAT_ERROR("新密码格式错误"),
    PASSWORD_NOT_MATCH("两次密码不一致"),
    CANNOT_MODIFY_OWN_ROLE("无法修改自己的角色"),
    CANNOT_MODIFY_USER_ROLE("无法修改用户角色"),
    CANNOT_DISABLE_OWN_ACCOUNT("无法禁用自己的账号"),
    INVALID_ROLE("无效的角色"),
    INVALID_STATUS("无效的状态"),
    CANNOT_RESET_OWN_PASSWORD("请在后台个人中心重置自己的密码"),
    RESET_PASSWORD_SUCCESS("重置密码成功, 新密码为'{}'"),
    LOGOUT_SUCCESS("登出成功"),

    // 文章相关错误
    ARTICLE_NOT_FOUND("文章不存在"),
    ARTICLE_CREATE_FAILED("文章创建失败"),
    ARTICLE_UPDATE_FAILED("文章更新失败"),
    ARTICLE_DELETE_SUCCESS("文章删除成功, 已移至回收站"),
    ARTICLE_DELETE_FAILED("文章删除失败"),
    ARTICLE_ID_EMPTY("文章ID不能为空"),
    RELATED_ARTICLE_NOT_FOUND("相关文章不存在"),
    ARTICLE_TOP_SET_FAILED("文章置顶失败"),
    ARTICLE_REPORT_FAILED("举报文章失败"),
    ARTICLE_RESTORE_FAILED("文章恢复失败"),
    ARTICLE_DETAIL_GET_FAILED("获取文章详情失败"),
    ARTICLE_COMMENTS_GET_FAILED("获取文章评论失败"),
    ARTICLE_LIST_GET_FAILED("查询文章列表失败"),
    ARTICLE_COUNT_FAILED("统计文章数量失败"),
    QUERY_CONDITION_EMPTY("查询条件不能为空"),
    ARTICLE_AUDIT_FAILED("文章审核失败"),

    // 评论相关错误
    COMMENT_NOT_FOUND("评论不存在"),
    COMMENT_CREATE_FAILED("评论创建失败"),
    COMMENT_DELETE_FAILED("评论删除失败"),
    COMMENT_UPDATE_FAILED("评论更新失败"),
    COMMENT_LIKE_FAILED("评论点赞失败"),
    COMMENT_DELETE_FORBIDDEN("禁止删除该评论"),
    COMMENT_UPDATE_FORBIDDEN("禁止更新该评论"),
    COMMENT_APPROVE_FAILED("评论审核失败"),
    COMMENT_DELETED_SUCCESS("成功删除'{}'条评论"),

    // 分类相关错误
    CATEGORY_NOT_FOUND("分类不存在"),
    CATEGORY_CREATE_FAILED("分类创建失败"),
    CATEGORY_UPDATE_FAILED("分类更新失败"),
    CATEGORY_DELETE_FAILED("分类删除失败"),

    // 标签相关错误
    TAG_NOT_FOUND("标签不存在"),
    TAG_CREATE_FAILED("标签创建失败"),
    TAG_UPDATE_FAILED("标签更新失败"),
    TAG_STATUS_UPDATE_FAILED("标签状态切换失败"),
    TAG_DELETE_FAILED("标签删除失败"),
    TAG_RELATED_FAILED("标签关联失败"),
    TAG_MORE_THAN_TEN("文章标签不能超过10个"),
    TAG_IS_DELETED("标签已删除"),
    TAG_DISABLED("标签 '{}' 已被禁用,无法创建"),
    TAG_EXISTED("标签 '{}' 已存在"),

    // 文件相关错误
    FILE_EMPTY("文件为空"),
    FILE_TOO_LARGE("文件过大"),
    FILE_TYPE_NOT_ALLOWED("文件类型不允许"),
    FILE_UPLOAD_SUCCESS("文件上传成功"),
    FILE_UPLOAD_FAILED("文件上传失败"),
    FILE_URL_FAILED("获取文件URL失败"),
    FILE_DELETE_FAILED("文件删除失败"),

    // 通知相关错误
    NOTIFICATION_NOT_FOUND("通知不存在"),
    NOTIFICATION_CREATE_FAILED("通知创建失败"),
    NOTIFICATION_UPDATE_FAILED("通知更新失败"),
    NOTIFICATION_MARK_READ_SUCCESS("标记已读成功"),
    NOTIFICATION_DELETE_SUCCESS("删除通知成功"),

    // 关注相关错误
    FOLLOW_FAILED("关注失败"),
    UNFOLLOW_FAILED("取消关注失败"),
    FOLLOW_SELF_ERROR("不能关注自己"),

    // 点赞相关错误
    LIKE_FAILED("点赞失败"),
    UNLIKE_FAILED("取消点赞失败"),
    LIKE_SUCCESS("点赞成功"),
    LIKE_ALREADY_EXIST("您已点赞该文章"),
    UNLIKE_SUCCESS("取消点赞成功"),
    LIKE_NOT_YET("您尚未点赞该文章"),

    // 收藏相关错误
    COLLECTION_FAILED("收藏失败"),
    CANCEL_COLLECTION_FAILED("取消收藏失败"),
    COLLECTION_NOT_FOUND("收藏不存在"),
    COLLECTION_SUCCESS("收藏成功"),
    COLLECTION_ALREADY_EXIST("您已收藏该文章"),
    CANCEL_COLLECTION_SUCCESS("取消收藏成功"),
    COLLECTION_NOT_YET("您尚未收藏该文章"),

    // 转发相关错误
    SHARE_SUCCESS("转发成功"),
    SHARED_ALREADY("您已转发该文章"),
    SHARED_CANCEL_SUCCESS("取消转发成功"),
    SHARED_NOT_YET("您尚未转发该文章"),

    // 搜索相关错误
    SEARCH_FAILED("搜索失败"),
    SEARCH_KEYWORD_EMPTY("搜索关键词不能为空"),

    // 私信相关错误
    MESSAGE_SEND_FAILED("消息发送失败"),
    MESSAGE_MARK_READ_FAILED("消息标记已读失败"),
    MESSAGE_DELETE_FAILED("消息删除失败"),

    // 举报相关错误
    REPORT_SUCCESS("举报提交成功, 我们会尽快处理"),
    REPORT_FAILED("举报失败, 请稍后再试"),
    REPORTS_NOT_FOUND("举报列表为空")


    ;

    private final String message;

    ResponseCode(String message) {
        this.message = message;
    }

    /**
     * 直接使用String替换, 避免MessageFormat的单引号问题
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