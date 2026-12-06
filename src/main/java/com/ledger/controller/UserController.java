package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.dto.AuthDTO;
import com.ledger.service.UserService;
import com.ledger.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping("/profile") public Result<UserVO> profile() { return Result.ok(userService.profile()); }
    @PutMapping("/profile") public Result<Void> update(@RequestBody UserVO vo) { userService.updateProfile(vo); return Result.ok(); }
    @PutMapping("/password") public Result<Void> password(@Valid @RequestBody AuthDTO.Password dto) { userService.changePassword(dto); return Result.ok(); }
    @PutMapping("/avatar") public Result<Void> avatar(@RequestBody Map<String, String> body) { userService.uploadAvatar(body.get("url")); return Result.ok(); }
}
