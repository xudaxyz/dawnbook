package com.dawnbook.xxd.security;

import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.service.UserService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义UserDetailsService实现类, 用于从数据库中获取用户信息
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserService userService;

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        // 使用UserService获取用户信息, 确保avatar是完整URL
        User user = userService.getUserByUsername(username);

        // 如果用户不存在, 抛出异常
        if (user == null) {
            throw new UsernameNotFoundException("用户名不存在: " + username);
        }

        // 返回自定义的UserDetails实现
        return new UserDetailsImpl(user);
    }
}