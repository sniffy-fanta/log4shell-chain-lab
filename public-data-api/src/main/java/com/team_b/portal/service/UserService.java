package com.team_b.portal.service;

import com.team_b.portal.domain.User;
import com.team_b.portal.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    // 1. 회원가입 (중복 검증)
    public boolean signup(User user) {
        if (userMapper.findByUsername(user.getUsername()).isPresent()) {
            return false;
        }
        return userMapper.insertUser(user) > 0;
    }

    // 2. 로그인
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username).orElse(null);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }

    // 3. 회원 정보 업데이트
    public boolean updateProfile(User user) {
        return userMapper.updateUser(user) > 0;
    }

    // 4. 회원 탈퇴 처리
    public boolean leave(Long id) {
        return userMapper.deleteUser(id) > 0;
    }

    //5. 비밀번호 재설정
    public String resetPassword(String username, String email) {
        User user = userMapper.findByUsernameAndEmail(username, email);

        if (user == null) {
            return null;
        }

        String tempPassword = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        user.setPassword(tempPassword);

        userMapper.updateUser(user);

        return tempPassword;
    }
}
