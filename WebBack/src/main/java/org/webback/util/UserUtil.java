package org.webback.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.webback.entity.User;
import org.webback.service.UserService;

import java.util.function.Supplier;

@Component
public class UserUtil {
    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    UserService userService;

    public ResponseEntity<?> handleWithUser(String tokenHeader, Supplier<ResponseEntity<?>> action) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            if (!jwtUtil.isTokenValid(token)) {
                return ResponseEntity.status(401).body("无效的Token");
            }

            String username = jwtUtil.extractUsername(token);
            User user = userService.findByUsername(username);


            return action.get();
        } catch (Exception e) {
            return ResponseEntity.status(500).body("服务器内部错误：" + e.getMessage());
        }
    }
}
