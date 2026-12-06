package com.ledger.controller;
import com.ledger.common.PageResult;
import com.ledger.common.Result;
import com.ledger.dto.QueryDTO;
import com.ledger.service.BillService;
import com.ledger.vo.BillVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {
    private final BillService billService;
    @GetMapping public Result<PageResult<BillVO>> page(QueryDTO q) { return Result.ok(billService.page(q)); }
    @GetMapping("/export") public void export(QueryDTO q, HttpServletResponse response) throws IOException { billService.exportExcel(q, response); }
    @PostMapping("/import") public Result<Void> importExcel(@RequestParam("file") MultipartFile file) { billService.importExcel(file); return Result.ok(); }
}
