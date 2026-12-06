package com.ledger.vo;
import com.ledger.entity.User;
import lombok.Data;
@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String role;
    private Integer enabled;
    public static UserVO from(User u) {
        UserVO v = new UserVO();
        v.setId(u.getId()); v.setUsername(u.getUsername()); v.setNickname(u.getNickname());
        v.setAvatar(u.getAvatar()); v.setEmail(u.getEmail());
        v.setRole(u.getRole()); v.setEnabled(u.getEnabled());
        return v;
    }
}
