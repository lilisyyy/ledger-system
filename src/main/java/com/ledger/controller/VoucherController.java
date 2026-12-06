package com.ledger.controller;
import com.ledger.common.PageResult;
import com.ledger.common.Result;
import com.ledger.dto.QueryDTO;
import com.ledger.dto.VoucherDTO;
import com.ledger.service.VoucherService;
import com.ledger.vo.VoucherVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
public class VoucherController {
    private final VoucherService voucherService;
    @GetMapping public Result<PageResult<VoucherVO>> page(QueryDTO q) { return Result.ok(voucherService.page(q)); }
    @GetMapping("/{id}") public Result<VoucherVO> detail(@PathVariable Long id) { return Result.ok(voucherService.detail(id)); }
    @PostMapping public Result<Long> create(@Valid @RequestBody VoucherDTO dto) { return Result.ok(voucherService.create(dto)); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @Valid @RequestBody VoucherDTO dto) { voucherService.update(id, dto); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> remove(@PathVariable Long id) { voucherService.remove(id); return Result.ok(); }
}
