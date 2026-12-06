package com.ledger.service;

import com.ledger.common.PageResult;
import com.ledger.dto.QueryDTO;
import com.ledger.vo.BillVO;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface BillService {
    PageResult<BillVO> page(QueryDTO q);
    void exportExcel(QueryDTO q, HttpServletResponse response) throws IOException;
    void importExcel(org.springframework.web.multipart.MultipartFile file);
}
