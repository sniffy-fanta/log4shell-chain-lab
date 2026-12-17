package com.team_b.portal.service;

import com.team_b.portal.domain.Post;
import com.team_b.portal.dto.SliceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class PostService {
    private final RestTemplate restTemplate;

    @Value("${public-data-api.base-url}")
    private String apiBaseUrl;

    public SliceResponse<Post> getPostList(int page,
                                           int size,
                                           String searchType,
                                           String keyword,
                                           String startDate,
                                           String endDate) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(apiBaseUrl + "/api/posts")
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("searchType", searchType);

        if (keyword != null) builder.queryParam("keyword", keyword);
        if (startDate != null) builder.queryParam("startDate", startDate);
        if (endDate != null) builder.queryParam("endDate", endDate);

        ResponseEntity<SliceResponse<Post>> response = restTemplate.exchange(
                builder.toUriString(),
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<SliceResponse<Post>>() {}
        );
        return response.getBody();
    }

    public Post getPost(Long id) {
        return restTemplate.getForObject(apiBaseUrl + "/api/posts/" + id, Post.class);
    }

    public Post savePost(Post post) {
        Post saved = restTemplate.postForObject(apiBaseUrl + "/api/posts", post, Post.class);
        if (saved != null) {
            post.setId(saved.getId());
        }
        return post;
    }

    public void updatePost(Long id, Post post) {
        restTemplate.exchange(
                apiBaseUrl + "/api/posts/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(post),
                Void.class
        );
    }

    public void deletePost(Long id) {
        restTemplate.delete(apiBaseUrl + "/api/posts/" + id);
    }
}
