package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.entity.Category;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.CategoryService;
import com.ledger.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Override public List<Category> listMine(String type) {
        return list(Wrappers.<Category>lambdaQuery()
                .eq(Category::getUserId, UserContext.required())
                .eq(type != null && !type.isBlank(), Category::getType, type)
                .orderByAsc(Category::getId));
    }
    @Override public Long create(Category c) {
        c.setId(null); c.setUserId(UserContext.required());
        c.setEnabled(true); save(c); return c.getId();
    }
    @Override public void update(Long id, Category c) {
        Category old = getById(id);
        if (old == null || !old.getUserId().equals(UserContext.required())) throw new BusinessException("分类不存在");
        old.setName(c.getName()); old.setType(c.getType());
        old.setEnabled(c.getEnabled() == null ? true : c.getEnabled());
        updateById(old);
    }
    @Override public void remove(Long id) {
        Category c = getById(id);
        if (c == null || !c.getUserId().equals(UserContext.required())) throw new BusinessException("分类不存在");
        removeById(id);
    }
}
