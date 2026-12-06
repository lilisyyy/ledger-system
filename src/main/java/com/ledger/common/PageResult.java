package com.ledger.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
public class PageResult<T> {
    private long total;
    private long size;
    private long current;
    private List<T> records;

    public static <E, T> PageResult<T> of(IPage<E> page, Function<E, T> converter) {
        PageResult<T> r = new PageResult<>();
        r.setTotal(page.getTotal()); r.setSize(page.getSize()); r.setCurrent(page.getCurrent());
        r.setRecords(page.getRecords().stream().map(converter).collect(Collectors.toList()));
        return r;
    }
}
