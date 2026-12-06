package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.entity.Tag;
import java.util.List;

public interface TagService extends IService<Tag> {
    List<Tag> listMine();
    Long create(Tag tag);
    void update(Long id, String name);
    void remove(Long id);
}
