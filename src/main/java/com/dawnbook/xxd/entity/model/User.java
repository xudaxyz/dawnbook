package com.dawnbook.xxd.entity.model;

import com.dawnbook.xxd.entity.base.BaseEntity;
import com.dawnbook.xxd.serializer.AvatarUrlSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    /**
     * 密码(加密存储)
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 255, message = "密码长度必须在6-255个字符之间")
    private String password;

    /**
     * 昵称
     */
    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 个人简介
     */
    @Size(max = 500, message = "个人简介长度不能超过500个字符")
    private String profile;

    /**
     * 电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 头像URL
     */
    @JsonSerialize(using = AvatarUrlSerializer.class)
    private String avatar;

    /**
     * 用户角色
     */
    private Integer role;

    /**
     * 用户状态
     */
    private Integer status;

    /**
     * 粉丝数
     */
    private Long fansCount;

    /**
     * 关注数
     */
    private Long followCount;
    /**
     * 关注数
     */
    private Long collectCount;

    /**
     * 文章草稿数
     */
    private Long draftCount;

    /**
     * 文章数
     */
    private Long articleCount;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 生日
     */
    private LocalDate birthDate;

    /**
     * 个人网站
     */
    @Size(max = 100, message = "个人网站长度不能超过100个字符")
    private String website;

    /**
     * 个性签名
     */
    @Size(max = 100, message = "个性签名长度不能超过100个字符")
    private String signature;

    /**
     * 所在地
     */
    @Size(max = 50, message = "所在地长度不能超过50个字符")
    private String location;

    /**
     * 注册IP
     */
    private String registerIp;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    /**
     * 隐私设置
     */
    private Integer privacy;
}