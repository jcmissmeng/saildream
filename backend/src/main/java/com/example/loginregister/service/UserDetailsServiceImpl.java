package com.example.loginregister.service;

import com.example.loginregister.entity.User;
import com.example.loginregister.repository.UserRepository;
import com.example.loginregister.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户详情服务实现类
 * 实现Spring Security的UserDetailsService接口
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 根据用户名加载用户详情
     * 
     * @param username 用户名
     * @return 用户详情
     * @throws UsernameNotFoundException 用户名不存在异常
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 通过用户名查找用户
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        // 构建UserDetailsImpl实例
        return UserDetailsImpl.build(user);
    }

    /**
     * 根据邮箱加载用户详情
     * 
     * @param email 邮箱地址
     * @return 用户详情
     * @throws UsernameNotFoundException 邮箱不存在异常
     */
    @Transactional
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        // 通过邮箱查找用户
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("邮箱不存在: " + email));

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用: " + email);
        }

        // 构建UserDetailsImpl实例
        return UserDetailsImpl.build(user);
    }
}