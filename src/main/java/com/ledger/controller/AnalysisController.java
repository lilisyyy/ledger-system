package com.ledger.controller;
import com.ledger.common.Result;
import com.ledger.dto.QueryDTO;
import com.ledger.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {
    private final AnalysisService analysisService;
    @GetMapping("/overview") public Result<Map<String,Object>> overview(QueryDTO q) { return Result.ok(analysisService.overview(q)); }
    @GetMapping("/expense-pie") public Result<Map<String,Object>> pie(QueryDTO q) { return Result.ok(analysisService.expensePie(q)); }
    @GetMapping("/trend") public Result<Map<String,Object>> trend(QueryDTO q) { return Result.ok(analysisService.trend(q)); }
    @GetMapping("/category-compare") public Result<Map<String,Object>> compare(QueryDTO q) { return Result.ok(analysisService.categoryCompare(q)); }
    @GetMapping("/assets") public Result<Map<String,Object>> assets(QueryDTO q) { return Result.ok(analysisService.assets(q)); }
}
