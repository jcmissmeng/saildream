package com.example.loginregister.repository;

import com.example.loginregister.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户数据访问接口
 * 继承JpaRepository提供基本的CRUD操作
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户Optional对象
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱地址
     * @return 用户Optional对象
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return true-存在，false-不存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱地址
     * @return true-存在，false-不存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 更新用户最后登录时间
     * 
     * @param userId 用户ID
     * @param loginTime 登录时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginTime = :loginTime, u.updatedTime = :loginTime WHERE u.id = :userId")
    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
    
    /**
     * 增加登录失败次数
     * 
     * @param userId 用户ID
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE User u SET u.loginAttempts = u.loginAttempts + 1, u.updatedTime = CURRENT_TIMESTAMP WHERE u.id = :userId")
    int incrementLoginAttempts(@Param("userId") Long userId);
    
    /**
     * 重置登录失败次数
     * 
     * @param userId 用户ID
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE User u SET u.loginAttempts = 0, u.lockTime = null, u.updatedTime = CURRENT_TIMESTAMP WHERE u.id = :userId")
    int resetLoginAttempts(@Param("userId") Long userId);
    
    /**
     * 锁定用户账户
     * 
     * @param userId 用户ID
     * @param lockTime 锁定时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE User u SET u.lockTime = :lockTime, u.updatedTime = CURRENT_TIMESTAMP WHERE u.id = :userId")
    int lockUserAccount(@Param("userId") Long userId, @Param("lockTime") LocalDateTime lockTime);
    
    /**
     * 根据用户名或邮箱查找用户
     * 
     * @param username 用户名
     * @param email 邮箱地址
     * @return 用户Optional对象
     */
    @Query("SELECT u FROM User u WHERE u.username = :username OR u.email = :email")
    Optional<User> findByUsernameOrEmail(@Param("username") String username, @Param("email") String email);
    
    /**
     * 根据状态统计用户数量
     * 
     * @param status 用户状态
     * @return 用户数量
     */
    long countByStatus(Integer status);
}