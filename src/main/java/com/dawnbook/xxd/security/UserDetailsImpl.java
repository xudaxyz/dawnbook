package com.dawnbook.xxd.security;

import com.dawnbook.xxd.constant.DawnConstant;
import com.dawnbook.xxd.entity.model.User;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;
import java.util.List;

import java.util.Collection;

/**
 * 自定义UserDetails实现类, 用于包装用户信息
 */
public class UserDetailsImpl implements UserDetails {

    /**
     * -- GETTER --
     * 获取原始用户对象
     */
    @Getter
    private final User user;
    private List<GrantedAuthority> authorities;

    public UserDetailsImpl(User user) {
        this.user = user;
        // 这里简化处理, 实际项目中应该从数据库获取用户角色
        if (user.getRole() != null) {
            this.authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole())
            );
        }
    }

    @NotNull
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @NotNull
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonLocked() {
        return DawnConstant.ENABLED.equals(user.getStatus());
    }

    @Override
    public boolean isEnabled() {
        return DawnConstant.ENABLED.equals(user.getStatus());
    }

}