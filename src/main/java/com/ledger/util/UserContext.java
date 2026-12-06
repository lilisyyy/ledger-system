package com.ledger.util;

/** 当前登录用户上下文（线程隔离） */
public class UserContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    public static void set(Long id) { USER_ID.set(id); }
    public static Long get() { return USER_ID.get(); }
    public static Long required() {
        Long id = USER_ID.get();
        if (id == null) throw new com.ledger.common.BusinessException(401, "未登录或登录已过期");
        return id;
    }
    public static void clear() { USER_ID.remove(); }
}
