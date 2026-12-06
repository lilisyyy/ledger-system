package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.dto.QueryDTO;
import com.ledger.entity.Category;
import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> listMine(String type);
    Long create(Category c);
    void update(Long id, Category c);
    void remove(Long id);
}
