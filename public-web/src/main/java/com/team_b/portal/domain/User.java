
package com.team_b.portal.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String username;
    private String password;
    private String currentPassword;
    private String newPassword;
    private String newPasswordConfirm;
    private String email;
    private String address;
    private LocalDateTime createdAt;
}