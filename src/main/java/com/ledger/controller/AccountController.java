package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.dto.AccountDTO;
import com.ledger.service.AccountService;
import com.ledger.vo.AccountVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    @GetMapping public Result<List<AccountVO>> list() { return Result.ok(accountService.listMine()); }
    @GetMapping("/{id}") public Result<AccountVO> detail(@PathVariable Long id) { return Result.ok(accountService.detail(id)); }
    @PostMapping public Result<Long> create(@Valid @RequestBody AccountDTO dto) { return Result.ok(accountService.create(dto)); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AccountDTO dto) { accountService.update(id, dto); return Result.ok(); }
    @PostMapping("/{id}/toggle") public Result<Void> toggle(@PathVariable Long id) { accountService.toggle(id); return Result.ok(); }
}
