package com.team_b.portal.mapper;

import com.team_b.portal.domain.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {
    List<Post> findByPostList(@Param("offset") int offset,
                              @Param("sizePlusOne") int sizePlusOne,
                              @Param("searchType") String searchType,
                              @Param("keyword") String keyword,
                              @Param("startDate") String startDate,
                              @Param("endDate") String endDate);
    Post findByPost(@Param("id") Long id);
    void insertPost(Post post);
    void updatePost(Post post);
    void deletePost(@Param("id") Long id);
}
