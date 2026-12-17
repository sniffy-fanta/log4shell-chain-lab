package com.team_b.portal.mapper;
import com.team_b.portal.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    int insertUser(User user);
    Optional<User> findByUsername(@Param("username") String username);
    int updateUser(User user);
    int deleteUser(@Param("id") Long id);
    User findByUsernameAndEmail(@Param("username") String username, @Param("email") String email);
}
