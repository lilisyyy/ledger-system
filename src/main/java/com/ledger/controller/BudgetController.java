package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.entity.Budget;
import com.ledger.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;
    @GetMapping public Result<List<Map<String,Object>>> list(@RequestParam String month) { return Result.ok(budgetService.listWithUsage(month)); }
    @PostMapping public Result<Void> save(@RequestBody Budget b) { budgetService.saveBudget(b); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> remove(@PathVariable Long id) { budgetService.removeBudget(id); return Result.ok(); }
}
