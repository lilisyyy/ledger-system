package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.entity.Tag;
import com.ledger.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;
    @GetMapping public Result<List<Tag>> list() { return Result.ok(tagService.listMine()); }
    @PostMapping public Result<Long> create(@RequestBody Tag t) { return Result.ok(tagService.create(t)); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestParam String name) { tagService.update(id, name); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> remove(@PathVariable Long id) { tagService.remove(id); return Result.ok(); }
}
