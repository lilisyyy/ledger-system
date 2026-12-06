package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.entity.Category;
import com.ledger.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    @GetMapping public Result<List<Category>> list(@RequestParam(required=false) String type) { return Result.ok(categoryService.listMine(type)); }
    @PostMapping public Result<Long> create(@RequestBody Category c) { return Result.ok(categoryService.create(c)); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody Category c) { categoryService.update(id, c); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> remove(@PathVariable Long id) { categoryService.remove(id); return Result.ok(); }
}
