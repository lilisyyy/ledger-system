package com.ledger.service;

import com.ledger.common.PageResult;
import com.ledger.dto.AdminQueryDTO;
import com.ledger.dto.AuthDTO;
import com.ledger.entity.AdminLog;
import com.ledger.vo.AdminUserVO;
import java.util.Map;

/** 管理员端业务：登录、系统概览、用户管理、账务监管、操作日志 */
public interface AdminService {
    Map<String, Object> login(AuthDTO.Login dto);

    Map<String, Object> overview();

    PageResult<AdminUserVO> users(AdminQueryDTO q);

    Map<String, Object> userDetail(Long id);

    void setEnabled(Long id, Integer enabled);

    void resetPassword(Long id, String password);

    void removeUser(Long id);

    PageResult<Map<String, Object>> vouchers(AdminQueryDTO q);

    PageResult<Map<String, Object>> accounts(AdminQueryDTO q);

    PageResult<AdminLog> logs(AdminQueryDTO q);
}
