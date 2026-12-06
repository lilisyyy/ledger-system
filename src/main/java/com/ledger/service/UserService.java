package com.ledger.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ledger.common.PageResult;
import com.ledger.dto.AuthDTO;
import com.ledger.dto.QueryDTO;
import com.ledger.entity.User;
import com.ledger.vo.UserVO;
import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(AuthDTO.Login dto);
    Long register(AuthDTO.Register dto);
    UserVO profile();
    void updateProfile(UserVO vo);
    void changePassword(AuthDTO.Password dto);
    void uploadAvatar(String url);
}
