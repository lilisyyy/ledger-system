package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.dto.AuthDTO;
import com.ledger.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    @PostMapping("/login") public Result<Map<String,Object>> login(@Valid @RequestBody AuthDTO.Login dto) {
        return Result.ok(userService.login(dto));
    }
    @PostMapping("/register") public Result<Long> register(@Valid @RequestBody AuthDTO.Register dto) {
        return Result.ok(userService.register(dto));
    }
}
