package com.team_b.portal.controller;

import com.team_b.portal.domain.Post;
import com.team_b.portal.domain.User;
import com.team_b.portal.dto.SliceResponse;
import com.team_b.portal.service.FileStorageService;
import com.team_b.portal.service.PostService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@Controller
@RequestMapping("/board")
@AllArgsConstructor
public class PostController {

    private final PostService postService;
    private final FileStorageService fileStorageService;

    // 게시글 목록
    @GetMapping
    public String getPostList(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "all") String searchType,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String startDate,
                              @RequestParam(required = false) String endDate,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인이 필요한 페이지입니다.");
            return "redirect:/login";
        }

        SliceResponse<Post> postList =
                postService.getPostList(page, 10, searchType, keyword, startDate, endDate);

        model.addAttribute("postList", postList);

        // 검색 조건 유지용
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "public/board";
    }

    // 게시글 상세 조회
    @GetMapping("/{id}")
    public String getPost(@PathVariable Long id,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인이 필요한 페이지입니다.");
            return "redirect:/login";
        }

        Post post = postService.getPost(id);

        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "존재하지 않는 게시글입니다.");
            return "redirect:/board";
        }

        model.addAttribute("post", post);

        return "public/post_read";
    }

    // 첨부파일 다운로드
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) throws Exception {
        Post post = postService.getPost(id);

        if (post == null || post.getStoredFilename() == null || post.getStoredFilename().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = fileStorageService.load(post.getStoredFilename());
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        String originalFilename = post.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            originalFilename = post.getStoredFilename();
        }

        String encodedFilename = URLEncoder.encode(
                originalFilename,
                StandardCharsets.UTF_8
        ).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename
                )
                .body(resource);
    }

    // 게시글 수정 화면
    @GetMapping("/{id}/edit")
    public String editPostForm(@PathVariable Long id,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인이 필요한 페이지입니다.");
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("user");
        Post post = postService.getPost(id);

        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "존재하지 않는 게시글입니다.");
            return "redirect:/board";
        }

        if (!post.getAuthorId().equals(user.getUsername())) {
            redirectAttributes.addFlashAttribute("error", "작성자만 수정할 수 있습니다.");
            return "redirect:/board/" + id;
        }

        model.addAttribute("post", post);

        return "public/post_edit";
    }

    // 게시글 수정 처리
    @PostMapping("/{id}/edit")
    public String updatePost(@PathVariable Long id,
                             HttpSession session,
                             @ModelAttribute Post post,
                             @RequestParam(value = "file", required = false) MultipartFile file,
                             @RequestParam(value = "deleteFile", defaultValue = "false") boolean deleteFile,
                             RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인이 필요한 페이지입니다.");
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("user");
        Post findPost = postService.getPost(id);

        if (findPost == null) {
            redirectAttributes.addFlashAttribute("error", "존재하지 않는 게시글입니다.");
            return "redirect:/board";
        }

        if (!findPost.getAuthorId().equals(user.getUsername())) {
            redirectAttributes.addFlashAttribute("error", "작성자만 수정할 수 있습니다.");
            return "redirect:/board/" + id;
        }

        post.setId(id);
        post.setAuthorId(findPost.getAuthorId());

        String newStoredFilename = null;

        try {
            if (file != null && !file.isEmpty()) {
                // 새 파일 선택 → 기존 파일 교체
                FileStorageService.StoredFile storedFile = fileStorageService.store(file);

                post.setOriginalFilename(storedFile.getOriginalFilename());
                post.setStoredFilename(storedFile.getStoredFilename());

                newStoredFilename = storedFile.getStoredFilename();

            } else if (deleteFile) {
                // 삭제 버튼 클릭 → 첨부파일 제거
                post.setOriginalFilename(null);
                post.setStoredFilename(null);

            } else {
                // 아무것도 안 함 → 기존 파일 유지
                post.setOriginalFilename(findPost.getOriginalFilename());
                post.setStoredFilename(findPost.getStoredFilename());
            }

            postService.updatePost(id, post);

            // DB 수정 성공 후 실제 파일 정리
            if ((file != null && !file.isEmpty()) || deleteFile) {
                fileStorageService.delete(findPost.getStoredFilename());
            }

        } catch (Exception e) {
            e.printStackTrace();

            // 새 파일 저장은 됐는데 DB 수정 실패한 경우 새 파일 정리
            fileStorageService.delete(newStoredFilename);

            redirectAttributes.addFlashAttribute("error", "파일 처리 중 오류가 발생했습니다.");
            return "redirect:/board/" + id + "/edit";
        }
        redirectAttributes.addFlashAttribute("success", "게시글 수정이 완료되었습니다.");
        return "redirect:/board/" + id;
    }

    // 게시글 작성 화면
    @GetMapping("/write")
    public String writePostForm(HttpSession session,
                                RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인 후 글쓰기가 가능합니다.");
            return "redirect:/login";
        }

        return "public/post_write";
    }

    // 게시글 작성 처리
    @PostMapping("/write")
    public String savePost(HttpSession session,
                           @ModelAttribute Post post,
                           @RequestParam(value = "file", required = false) MultipartFile file,
                           RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인 후 글쓰기가 가능합니다.");
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("user");

        // author_id 컬럼에 username 문자열 저장
        post.setAuthorId(user.getUsername());

        String newStoredFilename = null;

        try {
            if (file != null && !file.isEmpty()) {
                FileStorageService.StoredFile storedFile = fileStorageService.store(file);

                post.setOriginalFilename(storedFile.getOriginalFilename());
                post.setStoredFilename(storedFile.getStoredFilename());

                newStoredFilename = storedFile.getStoredFilename();
            }

            postService.savePost(post);

        } catch (Exception e) {
            // 파일 저장은 됐는데 DB 저장 실패한 경우 새 파일 정리
            fileStorageService.delete(newStoredFilename);

            redirectAttributes.addFlashAttribute("error", "파일 업로드 중 오류가 발생했습니다.");
            return "redirect:/board/write";
        }
        redirectAttributes.addFlashAttribute("success", "게시글이 작성되었습니다.");
        return "redirect:/board/" + post.getId();
    }

    // 게시글 삭제
    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        if (session.getAttribute("user") == null) {
            redirectAttributes.addFlashAttribute("error", "로그인이 필요한 페이지입니다.");
            return "redirect:/login";
        }

        User user = (User) session.getAttribute("user");
        Post post = postService.getPost(id);

        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "존재하지 않는 게시글입니다.");
            return "redirect:/board";
        }

        if (!post.getAuthorId().equals(user.getUsername())) {
            redirectAttributes.addFlashAttribute("error", "작성자만 삭제할 수 있습니다.");
            return "redirect:/board/" + id;
        }

        postService.deletePost(id);

        // DB 삭제 후 실제 첨부파일도 삭제
        fileStorageService.delete(post.getStoredFilename());
        redirectAttributes.addFlashAttribute("success", "게시글이 삭제되었습니다.");
        return "redirect:/board";
    }
}