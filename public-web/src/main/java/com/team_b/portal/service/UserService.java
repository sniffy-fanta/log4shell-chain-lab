package com.team_b.portal.service;

import com.team_b.portal.domain.User;
import com.team_b.portal.dto.ResetPasswordRequest;
import com.team_b.portal.dto.ResetPasswordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class UserService {
    private final RestTemplate restTemplate;

    @Value("${public-data-api.base-url}")
    private String apiBaseUrl;

    public User login(String username, String password) {
        User request = new User();
        request.setUsername(username);
        request.setPassword(password);
        return restTemplate.postForObject(apiBaseUrl + "/api/users/login", request, User.class);
    }

    public boolean signup(User user) {
        Boolean result = restTemplate.postForObject(apiBaseUrl + "/api/users", user, Boolean.class);
        return Boolean.TRUE.equals(result);
    }

    public boolean updateProfile(User user) {
        ResponseEntity<Boolean> response = restTemplate.exchange(
                apiBaseUrl + "/api/users/" + user.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(user),
                Boolean.class
        );
        return Boolean.TRUE.equals(response.getBody());
    }

    public boolean leave(Long id) {
        ResponseEntity<Boolean> response = restTemplate.exchange(
                apiBaseUrl + "/api/users/" + id,
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                Boolean.class
        );
        return Boolean.TRUE.equals(response.getBody());
    }

    public String resetPassword(String username, String email) {
        ResetPasswordResponse response = restTemplate.postForObject(
                apiBaseUrl + "/api/users/reset-password",
                new ResetPasswordRequest(username, email),
                ResetPasswordResponse.class
        );
        return response == null ? null : response.getTempPassword();
    }
}
