package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ledger.common.BusinessException;
import com.ledger.dto.AuthDTO;
import com.ledger.entity.User;
import com.ledger.mapper.UserMapper;
import com.ledger.service.AccountService;
import com.ledger.service.UserService;
import com.ledger.util.JwtUtil;
import com.ledger.util.UserContext;
import com.ledger.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;
    private final AccountService accountService;

    @Override
    public Map<String, Object> login(AuthDTO.Login dto) {
        User user = getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername()));
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getEnabled() != null && user.getEnabled() == 0) {
            throw new BusinessException("账号已被停用，请联系管理员");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("token", jwtUtil.generate(user.getId(), user.getUsername()));
        map.put("userInfo", UserVO.from(user));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(AuthDTO.Register dto) {
        if (getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername())) != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null ? dto.getUsername() : dto.getNickname());
        // 注册用户一律为普通角色，避免通过注册接口获得管理员权限
        user.setRole("USER");
        user.setEnabled(1);
        save(user);
        accountService.initTemplates(user.getId());
        return user.getId();
    }

    @Override
    public UserVO profile() {
        return UserVO.from(getById(UserContext.required()));
    }

    @Override
    public void updateProfile(UserVO vo) {
        User user = getById(UserContext.required());
        user.setNickname(vo.getNickname());
        user.setEmail(vo.getEmail());
        updateById(user);
    }

    @Override
    public void changePassword(AuthDTO.Password dto) {
        User user = getById(UserContext.required());
        if (!encoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(encoder.encode(dto.getNewPassword()));
        updateById(user);
    }

    @Override
    public void uploadAvatar(String url) {
        User user = getById(UserContext.required());
        user.setAvatar(url);
        updateById(user);
    }
}
