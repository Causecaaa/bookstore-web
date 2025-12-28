package org.webback.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.webback.dto.LoginRequest;
import org.webback.entity.User;
import org.webback.exception.ForbiddenException;
import org.webback.exception.UnauthorizedException;
import org.webback.service.UserService;
import org.webback.util.AuthUtil;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthUtil authUtil;

    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request) {
        try {
            Object loginResult = userService.adminLogin(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(loginResult);
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (ForbiddenException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @GetMapping("/userList")
    public ResponseEntity<?> listAllUsers(@RequestHeader("Authorization") String tokenHeader) {
        return authUtil.handleWithAdmin(tokenHeader, () ->
                ResponseEntity.ok(userService.getAllRegularUsers())
        );
    }

    @DeleteMapping("/user/delete/{userId}")
    public ResponseEntity<?> logoutUser(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable Long userId
    ) {// 使用 authUtil 校验管理员身份权限，若校验通过则执行注销操作
        return authUtil.handleWithAdmin(tokenHeader, () -> {
            userService.logoutUserById(userId);
            return ResponseEntity.ok("用户已成功注销");
        });
    }
}
