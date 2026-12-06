package com.ledger.service;

import com.ledger.dto.QueryDTO;
import java.util.Map;

public interface AnalysisService {
    Map<String, Object> overview(QueryDTO q);
    Map<String, Object> expensePie(QueryDTO q);
    Map<String, Object> trend(QueryDTO q);
    Map<String, Object> categoryCompare(QueryDTO q);
    Map<String, Object> assets(QueryDTO q);
}
