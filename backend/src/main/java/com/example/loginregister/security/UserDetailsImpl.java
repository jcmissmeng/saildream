package com.example.loginregister.security;

import com.example.loginregister.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户详情实现类
 * 实现Spring Security的UserDetails接口
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
public class UserDetailsImpl implements UserDetails {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 加密后的密码
     */
    @JsonIgnore
    private String password;
    
    /**
     * 用户权限集合
     */
    private Collection<? extends GrantedAuthority> authorities;
    
    /**
     * 用户状态
     */
    private Boolean enabled;
    
    /**
     * 构造方法
     * 
     * @param id 用户ID
     * @param username 用户名
     * @param email 邮箱
     * @param password 密码
     * @param authorities 权限集合
     * @param enabled 是否启用
     */
    public UserDetailsImpl(Long id, String username, String email, String password,
                          Collection<? extends GrantedAuthority> authorities, Boolean enabled) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.enabled = enabled;
    }
    
    /**
     * 根据用户实体构建UserDetailsImpl实例
     * 
     * @param user 用户实体
     * @return UserDetailsImpl实例
     */
    public static UserDetailsImpl build(User user) {
        // 获取用户权限
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getRoleCode()))
                .collect(Collectors.toList());
        
        // 用户状态：1-正常，0-禁用
        boolean enabled = user.getStatus() == 1;
        
        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(), 
                user.getEmail(),
                user.getPassword(),
                authorities,
                enabled
        );
    }
    
    /**
     * 获取用户ID
     * 
     * @return 用户ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * 获取邮箱
     * 
     * @return 邮箱地址
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * 获取权限集合
     * 
     * @return 权限集合
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
    
    /**
     * 获取密码
     * 
     * @return 加密后的密码
     */
    @Override
    public String getPassword() {
        return password;
    }
    
    /**
     * 获取用户名
     * 
     * @return 用户名
     */
    @Override
    public String getUsername() {
        return username;
    }
    
    /**
     * 账户是否未过期
     * 
     * @return true-未过期
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    /**
     * 账户是否未锁定
     * 
     * @return true-未锁定
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    /**
     * 凭据是否未过期
     * 
     * @return true-未过期
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    /**
     * 账户是否启用
     * 
     * @return true-启用
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * 重写equals方法
     * 
     * @param o 比较对象
     * @return true-相等，false-不相等
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
    
    /**
     * 重写hashCode方法
     * 
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    /**
     * 重写toString方法
     * 
     * @return 字符串表示
     */
    @Override
    public String toString() {
        return "UserDetailsImpl{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}