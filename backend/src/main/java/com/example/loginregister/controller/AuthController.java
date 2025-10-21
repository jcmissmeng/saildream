package com.example.loginregister.controller;

import com.example.loginregister.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册、验证码等认证相关请求
 * 
 * @author System
 * @version 1.0
 * @since 2024-10-19
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求参数
     * @return 登录响应
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            String captcha = loginRequest.get("captcha");
            
            Map<String, Object> result = authService.authenticateUser(username, password);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", e.getMessage(),
                "code", 400
            ));
        }
    }

    /**
     * 用户注册
     * 
     * @param registerRequest 注册请求参数
     * @return 注册响应
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registerRequest) {
        try {
            String username = registerRequest.get("username");
            String email = registerRequest.get("email");
            String password = registerRequest.get("password");
            
            Map<String, Object> result = authService.registerUser(username, email, password);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", e.getMessage(),
                "code", 400
            ));
        }
    }

    /**
     * 获取验证码
     * 
     * @return 验证码响应
     */
    @GetMapping("/captcha")
    public ResponseEntity<?> getCaptcha() {
        try {
            // 生成简单的验证码（实际项目中应该使用专业的验证码库）
            String captchaText = generateSimpleCaptcha();
            String captchaKey = String.valueOf(System.currentTimeMillis());
            
            // 这里应该将验证码存储到数据库或缓存中
            // 暂时返回模拟数据
            
            return ResponseEntity.ok(Map.of(
                "captchaKey", captchaKey,
                "captchaImage", "data:image/svg+xml;base64," + generateBase64CaptchaImage(captchaText),
                "message", "验证码获取成功"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "验证码获取失败",
                "code", 500
            ));
        }
    }

    /**
     * 刷新Token
     * 
     * @param refreshRequest 刷新请求
     * @return 新的Token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> refreshRequest) {
        try {
            String token = refreshRequest.get("token");
            Map<String, Object> result = authService.refreshToken(token);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Token刷新失败",
                "code", 400
            ));
        }
    }

    /**
     * 用户退出登录
     * 
     * @param request HTTP请求
     * @return 退出结果
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        try {
            // 在实际项目中，这里应该清理用户会话或Token
            return ResponseEntity.ok(Map.of(
                "message", "退出登录成功",
                "code", 200
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "退出登录失败",
                "code", 500
            ));
        }
    }

    /**
     * 生成简单验证码文本
     * 
     * @return 验证码文本
     */
    private String generateSimpleCaptcha() {
        // 生成4位数字验证码
        return String.valueOf((int) ((Math.random() * 9000) + 1000));
    }

    /**
     * 生成Base64格式的验证码图片
     * 
     * @param captchaText 验证码文本
     * @return Base64编码的图片
     */
    private String generateBase64CaptchaImage(String captchaText) {
        // 生成简单的SVG验证码图片
        String svg = String.format(
            "<svg width='120' height='40' xmlns='http://www.w3.org/2000/svg'>" +
            "<rect width='120' height='40' fill='#f5f5f5'/>" +
            "<text x='60' y='25' font-family='Arial' font-size='18' text-anchor='middle' fill='#333'>%s</text>" +
            "</svg>",
            captchaText
        );
        
        return java.util.Base64.getEncoder().encodeToString(svg.getBytes());
    }
}