package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.dto.QueryDTO;
import com.ledger.entity.Budget;
import java.util.List;
import java.util.Map;

public interface BudgetService extends IService<Budget> {
    void saveBudget(Budget budget);
    List<Map<String, Object>> listWithUsage(String month);
    void removeBudget(Long id);
}
