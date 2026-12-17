package com.team_b.portal.domain;

import com.team_b.portal.utill.AESUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminUser {
    private Long id;
    private String username;
    private String password;
    private LocalDateTime createdAt;

    public String encrypt() {
        try {
            String value = username + ":" + id;
            return AESUtil.encrypt(value);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void decrypt(String result){
        try {
            String user = AESUtil.decrypt(result);
            this.username = user.split(":")[0];
            this.id = Long.valueOf(user.split(":")[1]);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
