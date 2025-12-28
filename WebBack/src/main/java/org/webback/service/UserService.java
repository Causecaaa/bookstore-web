package org.webback.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.webback.entity.User;
import org.webback.exception.ForbiddenException;
import org.webback.exception.UnauthorizedException;
import org.webback.repository.UserRepository;
import org.webback.util.JwtUtil;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User registerUser(String username, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus(0);
        user.setRole("user");
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean authenticate(String username, String rawPassword) {
        User user = findByUsername(username);
        return user != null && passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public List<User> getAllRegularUsers() {
        return userRepository.findByRole("user");
    }

    public Map<String, Object> login(String username, String rawPassword) {
        Map<String, Object> result = new HashMap<>();

        if (!authenticate(username, rawPassword)) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }

        User user = findByUsername(username);
        String token = jwtUtil.generateToken(user.getUsername(), user.getId().toString());

        result.put("userId", user.getId());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());
        result.put("success", true);
        result.put("token", token);
        return result;
    }

    public Object adminLogin(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UnauthorizedException("用户名不存在");
        }
        if (!authenticate(username, password)) {   // 这里用authenticate代替checkPassword
            throw new UnauthorizedException("密码错误");
        }
        if (!"admin".equalsIgnoreCase(user.getRole())) {
            throw new ForbiddenException("无权限登录");
        }
        return login(username, password);
    }



    public ResponseEntity<?> getUserInfoByToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("缺少或无效的Authorization头");
        }

        String token = authorization.substring(7);

        if (!jwtUtil.isTokenValid(token)) {
            return ResponseEntity.status(401).body("无效或过期的Token");
        }

        String username = jwtUtil.extractUsername(token);
        if (username == null) {
            return ResponseEntity.status(401).body("无效或过期的Token");
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());

        return ResponseEntity.ok(data);
    }

    public ResponseEntity<?> updateUserProfile(String authorization, Map<String, String> updateData) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("缺少或无效的Authorization头");
        }
        String token = authorization.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            return ResponseEntity.status(401).body("无效或过期的Token");
        }

        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body("用户不存在");
        }

        // 获取传来的新信息
        String newUsername = updateData.get("username");
        String newEmail = updateData.get("email");
        String newPhone = updateData.get("phone");

        // 更新字段
        if (newUsername != null && !newUsername.isEmpty()) {
            user.setUsername(newUsername);
        }
        if (newEmail != null) {
            user.setEmail(newEmail);
        }
        if (newPhone != null) {
            user.setPhone(newPhone);
        }
        user.setStatus(1);  // 状态设置为1

        userRepository.save(user);

        return ResponseEntity.ok("更新成功");
    }

    public void checkAdmin(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("缺少或格式错误的token");
        }
        String token = authHeader.substring(7);

        if (!jwtUtil.isTokenValid(token)) {
            throw new RuntimeException("token无效或已过期");
        }

        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 假设 User 实体里有 role 字段
        if (!"admin".equals(user.getRole())) {
            throw new RuntimeException("无权限操作");
        }
    }

    public void logoutUserById(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("用户不存在");
        }
        userRepository.deleteById(userId);
    }

}
