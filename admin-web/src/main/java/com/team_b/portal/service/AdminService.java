package com.team_b.portal.service;

import com.team_b.portal.domain.AdminUser;
import com.team_b.portal.domain.Post;
import com.team_b.portal.domain.User;
import com.team_b.portal.dto.SliceResponse;
import com.team_b.portal.mapper.AdminMapper;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class AdminService {
    @Autowired
    private AdminMapper adminMapper;

    public boolean checkAdmin(String result){
        AdminUser adminUser = new AdminUser();
        adminUser.decrypt(result);
        AdminUser findAdminUser = adminMapper.findById(adminUser.getId()).orElse(new AdminUser());
        return findAdminUser.getUsername().equals(adminUser.getUsername());
    }

    //로그인
    public String login(String username, String password) {
        AdminUser adminUser = adminMapper.findByUsername(username, password).orElse(null);

        if (adminUser != null) {
            return adminUser.encrypt();
        }

        return null;
    }

    public SliceResponse<User> getUserList(int page, int size){
        int offset = page * size;

        List<User> users =
                adminMapper.findByUserList(offset, size + 1);

        boolean hasNext = false;

        if(users.size() > size){
            hasNext = true;
            users.remove(size);
        }

        return new SliceResponse<>(
                users,
                hasNext,
                page
        );
    }

    public SliceResponse<Post> getPostList(int page,
                                           int size,
                                           String orderBy,
                                           String searchType,
                                           String keyword,
                                           String startDate,
                                           String endDate) {
        int offset = page * size;

        if (keyword != null) {
            keyword = keyword.trim();
        }

        List<Post> posts =
                adminMapper.findByPostList(offset, size + 1, orderBy, searchType, keyword, startDate, endDate);

        boolean hasNext = false;

        if (posts.size() > size) {
            hasNext = true;
            posts.remove(size);
        }

        return new SliceResponse<>(
                posts,
                hasNext,
                page
        );
    }
}