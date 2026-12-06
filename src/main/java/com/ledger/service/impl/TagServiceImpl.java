package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.entity.Tag;
import com.ledger.mapper.TagMapper;
import com.ledger.service.TagService;
import com.ledger.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
    @Override public List<Tag> listMine() {
        return list(Wrappers.<Tag>lambdaQuery().eq(Tag::getUserId, UserContext.required()).orderByAsc(Tag::getId));
    }
    @Override public Long create(Tag tag) {
        tag.setId(null); tag.setUserId(UserContext.required()); save(tag); return tag.getId();
    }
    @Override public void update(Long id, String name) {
        Tag t = getById(id);
        if (t == null || !t.getUserId().equals(UserContext.required())) throw new BusinessException("标签不存在");
        t.setName(name); updateById(t);
    }
    @Override public void remove(Long id) {
        Tag t = getById(id);
        if (t == null || !t.getUserId().equals(UserContext.required())) throw new BusinessException("标签不存在");
        removeById(id);
    }
}
