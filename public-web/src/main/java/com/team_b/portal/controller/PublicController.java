package com.team_b.portal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.ui.Model;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;


@Controller
public class PublicController {

    @GetMapping("/")
    public String index() {
        return "public/index";
    }

    //게시판 목록페이지
    //@GetMapping("/board")
    public String board(Model model) {
        List<Map<String, Object>> postList = new ArrayList<>();

        Map<String, Object> post = new HashMap<>();
        post.put("id", 1);
        post.put("title", "사내업무포털 이용 안내");
        post.put("authorName", "admin");
        post.put("createdAt", "2026-06-10");
        post.put("originalFilename", "업무자료.pdf");

        postList.add(post);

        model.addAttribute("postList", postList);
        model.addAttribute("keyword", "");

        return "public/board";
    }
    /*
    @GetMapping("/board/read")
    public String postRead() {
        return "public/post_read";
    }

    @GetMapping("/board/write")
    public String postWrite() {
        return "public/post_write";
    }

    @GetMapping("/board/edit")
    public String postEdit() {
        return "public/post_edit";
    }
    */
}
