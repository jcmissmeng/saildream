package com.example.loginregister.service;

import com.example.loginregister.entity.User;
import com.example.loginregister.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 用户服务类
 * 处理用户相关的业务逻辑
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 根据ID获取用户
     * 
     * @param id 用户ID
     * @return 用户实体
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + id));
    }

    /**
     * 根据用户名获取用户
     * 
     * @param username 用户名
     * @return 用户实体
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + username));
    }

    /**
     * 根据邮箱获取用户
     * 
     * @param email 邮箱地址
     * @return 用户实体
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("用户不存在: " + email));
    }

    /**
     * 获取所有用户
     * 
     * @return 用户列表
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 更新用户信息
     * 
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新后的用户
     */
    public User updateUser(Long id, User user) {
        User existingUser = getUserById(id);
        
        // 更新基本信息
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }
        
        existingUser.setUpdatedTime(LocalDateTime.now());
        
        return userRepository.save(existingUser);
    }

    /**
     * 修改用户密码
     * 
     * @param id 用户ID
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @return true-修改成功
     */
    public boolean changePassword(Long id, String currentPassword, String newPassword) {
        User user = getUserById(id);
        
        // 验证当前密码
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("当前密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedTime(LocalDateTime.now());
        
        userRepository.save(user);
        
        return true;
    }

    /**
     * 重置用户密码
     * 
     * @param id 用户ID
     * @param newPassword 新密码
     * @return true-重置成功
     */
    public boolean resetPassword(Long id, String newPassword) {
        User user = getUserById(id);
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedTime(LocalDateTime.now());
        
        userRepository.save(user);
        
        return true;
    }

    /**
     * 启用或禁用用户
     * 
     * @param id 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 更新后的用户
     */
    public User updateUserStatus(Long id, Integer status) {
        User user = getUserById(id);
        
        user.setStatus(status);
        user.setUpdatedTime(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    /**
     * 删除用户
     * 
     * @param id 用户ID
     * @return true-删除成功
     */
    public boolean deleteUser(Long id) {
        User user = getUserById(id);
        
        userRepository.delete(user);
        
        return true;
    }

    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return true-存在，false-不存在
     */
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱地址
     * @return true-存在，false-不存在
     */
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * 解锁用户账户
     * 
     * @param id 用户ID
     * @return true-解锁成功
     */
    public boolean unlockUserAccount(Long id) {
        User user = getUserById(id);
        
        userRepository.resetLoginAttempts(id);
        
        return true;
    }

    /**
     * 获取用户统计信息
     * 
     * @return 统计信息Map
     */
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(1);
        long inactiveUsers = userRepository.countByStatus(0);
        
        statistics.put("totalUsers", totalUsers);
        statistics.put("activeUsers", activeUsers);
        statistics.put("inactiveUsers", inactiveUsers);
        
        return statistics;
    }
}