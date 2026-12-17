package com.team_b.portal.controller;

import com.team_b.portal.domain.AdminUser;
import com.team_b.portal.domain.Post;
import com.team_b.portal.domain.User;
import com.team_b.portal.dto.SliceResponse;
import com.team_b.portal.service.AdminService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {
    @Autowired
    private final AdminService adminService;

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("adminUser") != null) {
            return "admin/dashboard";
        }
        return "admin/admin_login";
    }

    @GetMapping("/dashboard")
    public String dashBoardPage(HttpSession session) {
        if (session.getAttribute("adminUser") == null) {
            return "admin/login";
        }
        return "admin/dashboard";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam(value = "password", required = false) String password,
                               HttpSession session, Model model) {
        String admin = adminService.login(username, password);
        if (admin != null) {
            session.setAttribute("adminUser", admin);
            return "admin/dashboard";
        } else {
            model.addAttribute("error", "아이디 또는 비밀번호가 틀렸습니다.");
            return "admin/admin_login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "admin/admin_login";
    }

    @GetMapping("/user-list")
    public String getUserList(@RequestParam(defaultValue = "0") int page, HttpSession session, Model model){
        Object admin = session.getAttribute("adminUser");
        if (admin != null) {
            if(adminService.checkAdmin(admin.toString())){
                SliceResponse<User> userList = adminService.getUserList(page, 3);
                model.addAttribute("userList", userList);
                return "admin/users";
            }
        }
        return "admin/error";
    }

    @GetMapping("/post-list")
    public String getPostList(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "id DESC") String orderBy,
                              @RequestParam(defaultValue = "all") String searchType,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String startDate,
                              @RequestParam(required = false) String endDate,
                              HttpSession session,
                              Model model) {

        Object admin = session.getAttribute("adminUser");

        if (admin != null) {
            if (adminService.checkAdmin(admin.toString())) {
                try {
                    SliceResponse<Post> postList =
                            adminService.getPostList(page, 3, orderBy, searchType, keyword, startDate, endDate);

                    model.addAttribute("postList", postList);
                    model.addAttribute("orderBy", orderBy);
                    model.addAttribute("searchType", searchType);
                    model.addAttribute("keyword", keyword);
                    model.addAttribute("startDate", startDate);
                    model.addAttribute("endDate", endDate);

                    return "admin/posts";

                } catch (Exception e) {
                    e.printStackTrace();

                    // DB 에러 메시지는 출력하지 않음
                    // 참 조건 payload에서 SQL 에러가 나면 이 페이지만 보이게 함
                    return "admin/error";
                }
            }
        }

        return "admin/error";
    }
}