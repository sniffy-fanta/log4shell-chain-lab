package com.team_b.portal.service;

import com.team_b.portal.domain.Post;
import com.team_b.portal.dto.SliceResponse;
import com.team_b.portal.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;

    public SliceResponse<Post> getPostList(int page,
                                           int size,
                                           String searchType,
                                           String keyword,
                                           String startDate,
                                           String endDate) {
        int offset = page * size;

        if (keyword != null) {
            keyword = keyword.trim();
        }

        List<Post> posts =
                postMapper.findByPostList(offset, size + 1, searchType, keyword, startDate, endDate);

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

    public Post getPost(Long id) {
        return postMapper.findByPost(id);
    }

    public Post savePost(Post post) {
        postMapper.insertPost(post);
        return post;
    }

    public void updatePost(Long id, Post post) {
        post.setId(id);
        postMapper.updatePost(post);
    }

    public void deletePost(Long id) {
        postMapper.deletePost(id);
    }
}