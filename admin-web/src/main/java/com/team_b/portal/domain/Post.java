package com.team_b.portal.domain;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Post {
    private Long id;
    private String title;
    private String content;
    private String authorId;
    private String originalFilename;
    private String storedFilename;
    private LocalDateTime createdAt;
}