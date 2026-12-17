package com.team_b.portal.mapper;

import com.team_b.portal.domain.AdminUser;
import com.team_b.portal.domain.Post;
import com.team_b.portal.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface AdminMapper {
    Optional<AdminUser> findByUsername(@Param("username") String username,
                                       @Param("password") String password);
    Optional<AdminUser> findById(@Param("adminUserId") Long adminUserId);
    List<User> findByUserList(@Param("offset") int offset, @Param("sizePlusOne") int sizePlusOne);
    List<Post> findByPostList(@Param("offset") int offset,
                              @Param("sizePlusOne") int sizePlusOne,
                              @Param("orderBy") String orderBy,
                              @Param("searchType") String searchType,
                              @Param("keyword") String keyword,
                              @Param("startDate") String startDate,
                              @Param("endDate") String endDate);
}
