package com.ledger.controller;

import com.ledger.common.PageResult;
import com.ledger.common.Result;
import com.ledger.dto.AdminQueryDTO;
import com.ledger.dto.AuthDTO;
import com.ledger.entity.AdminLog;
import com.ledger.service.AdminService;
import com.ledger.vo.AdminUserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理员端接口：与用户端 /api/** 隔离，统一由 AdminService 校验角色 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AuthDTO.Login dto) {
        return Result.ok(adminService.login(dto));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(adminService.overview());
    }

    @GetMapping("/users")
    public Result<PageResult<AdminUserVO>> users(AdminQueryDTO q) {
        return Result.ok(adminService.users(q));
    }

    @GetMapping("/users/{id}")
    public Result<Map<String, Object>> userDetail(@PathVariable Long id) {
        return Result.ok(adminService.userDetail(id));
    }

    @PutMapping("/users/{id}/enabled")
    public Result<Void> setEnabled(@PathVariable Long id, @RequestParam Integer enabled) {
        adminService.setEnabled(id, enabled);
        return Result.ok();
    }

    @PutMapping("/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.resetPassword(id, body.get("password"));
        return Result.ok();
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> removeUser(@PathVariable Long id) {
        adminService.removeUser(id);
        return Result.ok();
    }

    @GetMapping("/vouchers")
    public Result<PageResult<Map<String, Object>>> vouchers(AdminQueryDTO q) {
        return Result.ok(adminService.vouchers(q));
    }

    @GetMapping("/accounts")
    public Result<PageResult<Map<String, Object>>> accounts(AdminQueryDTO q) {
        return Result.ok(adminService.accounts(q));
    }

    @GetMapping("/logs")
    public Result<PageResult<AdminLog>> logs(AdminQueryDTO q) {
        return Result.ok(adminService.logs(q));
    }
}
