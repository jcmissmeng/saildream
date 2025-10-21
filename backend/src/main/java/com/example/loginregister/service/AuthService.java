package com.example.loginregister.service;

import com.example.loginregister.entity.User;
import com.example.loginregister.repository.UserRepository;
import com.example.loginregister.security.JwtUtils;
import com.example.loginregister.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 认证服务类
 * 处理用户登录、注册、令牌刷新等认证相关操作
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    /**
     * 最大登录尝试次数
     */
    @Value("${app.security.max-login-attempts}")
    private int maxLoginAttempts;

    /**
     * 账户锁定时间（分钟）
     */
    @Value("${app.security.lock-time-minutes}")
    private int lockTimeMinutes;

    /**
     * 用户登录认证
     * 
     * @param username 用户名或邮箱
     * @param password 密码
     * @return 认证结果，包含JWT令牌和用户信息
     * @throws Exception 认证异常
     */
    public Map<String, Object> authenticateUser(String username, String password) throws Exception {
        try {
            // 查找用户（支持用户名或邮箱登录）
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (!userOptional.isPresent()) {
                userOptional = userRepository.findByEmail(username);
            }
            
            if (!userOptional.isPresent()) {
                throw new BadCredentialsException("用户名或密码错误");
            }
            
            User user = userOptional.get();
            
            // 检查用户状态
            if (user.getStatus() == 0) {
                throw new DisabledException("账户已被禁用");
            }
            
            // 检查账户是否被锁定
            if (user.isAccountLocked()) {
                throw new DisabledException("账户已被锁定，请稍后再试");
            }
            
            // 检查登录尝试次数
            if (user.getLoginAttempts() != null && user.getLoginAttempts() >= maxLoginAttempts) {
                // 锁定账户
                user.lockAccount(lockTimeMinutes);
                userRepository.save(user);
                throw new DisabledException("登录失败次数过多，账户已被锁定");
            }
            
            // 执行认证
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            // 设置认证上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 生成JWT令牌
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            // 重置登录失败次数
            userRepository.resetLoginAttempts(user.getId());
            
            // 更新最后登录时间
            userRepository.updateLastLoginTime(user.getId(), LocalDateTime.now());
            
            // 构建响应数据
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("type", "Bearer");
            response.put("user", buildUserInfo(userDetails));
            
            return response;
            
        } catch (BadCredentialsException e) {
            // 登录失败，增加尝试次数
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (!userOptional.isPresent()) {
                userOptional = userRepository.findByEmail(username);
            }
            
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                userRepository.incrementLoginAttempts(user.getId());
                
                // 检查是否达到锁定阈值
                if (user.getLoginAttempts() + 1 >= maxLoginAttempts) {
                    userRepository.lockUserAccount(user.getId(), LocalDateTime.now().plusMinutes(lockTimeMinutes));
                }
            }
            
            throw new BadCredentialsException("用户名或密码错误");
            
        } catch (DisabledException e) {
            throw e;
        }
    }

    /**
     * 刷新JWT令牌
     * 
     * @param token 原始令牌
     * @return 新的令牌信息
     */
    public Map<String, Object> refreshToken(String token) {
        String refreshedToken = jwtUtils.refreshToken(token);
        
        if (refreshedToken == null) {
            throw new RuntimeException("令牌刷新失败");
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", refreshedToken);
        response.put("type", "Bearer");
        
        return response;
    }

    /**
     * 用户注册
     * 
     * @param username 用户名
     * @param email 邮箱
     * @param password 密码
     * @return 注册成功的用户信息
     */
    public Map<String, Object> registerUser(String username, String email, String password) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        // 创建新用户
        User user = new User(username, email, passwordEncoder.encode(password));
        
        // 保存用户
        User savedUser = userRepository.save(user);
        
        // 构建响应数据
        Map<String, Object> response = new HashMap<>();
        response.put("message", "用户注册成功");
        response.put("user", buildUserInfo(savedUser));
        
        return response;
    }

    /**
     * 构建用户信息
     * 
     * @param userDetails 用户详情
     * @return 用户信息Map
     */
    private Map<String, Object> buildUserInfo(UserDetailsImpl userDetails) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", userDetails.getId());
        userInfo.put("username", userDetails.getUsername());
        userInfo.put("email", userDetails.getEmail());
        userInfo.put("authorities", userDetails.getAuthorities());
        
        return userInfo;
    }

    /**
     * 构建用户信息
     * 
     * @param user 用户实体
     * @return 用户信息Map
     */
    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("status", user.getStatus());
        
        return userInfo;
    }

    /**
     * 获取当前认证用户
     * 
     * @return 当前用户详情
     */
    public UserDetailsImpl getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            return (UserDetailsImpl) authentication.getPrincipal();
        }
        
        return null;
    }

    /**
     * 验证当前用户令牌
     * 
     * @return true-有效，false-无效
     */
    public boolean validateCurrentToken() {
        UserDetailsImpl currentUser = getCurrentUser();
        return currentUser != null;
    }
}