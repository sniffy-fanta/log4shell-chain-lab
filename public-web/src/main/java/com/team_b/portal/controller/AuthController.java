package com.team_b.portal.controller;

//1. Log4j 2 라이브러리 임포트
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.stereotype.Controller;
import com.team_b.portal.domain.User;
import com.team_b.portal.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Objects;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    //클래스 내부에 로거 객체 선언
    private static final Logger logger = LogManager.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    //로그인 페이지 이동
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/mypage";
        }
        return "public/login";
    }

    //로그인 (세션 생성)
    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session, Model model) {
        //[취약점 주입 부분]로그인 성공/실패 여부와 관계없이 입력값을 무조건 로깅
        logger.info("로그인 시도 유저 아이디: {}", username);

        User user = userService.login(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            return "redirect:/";
        } else {
            model.addAttribute("error", "아이디 또는 비밀번호가 틀렸습니다.");
            return "public/login";
        }
    }

    // 로그아웃
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    //회원가입 페이지 이동
    @GetMapping("/signup")
    public String signupPage() {
        return "public/signup";
    }

    //회원가입 처리
    @PostMapping("/signup")
    public String processSignup(@ModelAttribute User user, Model model) {
        if (userService.signup(user)) {
            return "redirect:/login";
        } else {
            model.addAttribute("error", "이미 존재하는 사용자 아이디입니다.");
            return "public/signup";
        }
    }

    //마이페이지 이동
    @GetMapping("/mypage")
    public String myPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loggedInUser);
        return "public/mypage";
    }
    //회원정보 수정 페이지 이동
    @GetMapping("/mypage/edit")
    public String myPageEdit(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loggedInUser);
        return "public/mypage_edit";
    }

    //회원정보 수정 처리
    @PostMapping("/mypage/edit")
    public String processEdit(@RequestParam(required = false) String currentPassword,
                              @RequestParam(required = false) String newPassword,
                              @RequestParam(required = false) String newPasswordConfirm,
                              @RequestParam String email,
                              @RequestParam(required = false) String address,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        String inputEmail = normalize(email);
        String inputAddress = normalize(address);
        String inputCurrentPassword = normalize(currentPassword);
        String inputNewPassword = normalize(newPassword);
        String inputNewPasswordConfirm = normalize(newPasswordConfirm);

        //수정 시 현재 비밀번호 필수
        if (inputCurrentPassword.isBlank()) {
            model.addAttribute("user", loggedInUser);
            model.addAttribute("error", "현재 비밀번호를 입력해주세요.");
            return "public/mypage_edit";
        }

        //현재 비밀번호 검증
        if (!loggedInUser.getPassword().equals(inputCurrentPassword)) {
            model.addAttribute("user", loggedInUser);
            model.addAttribute("error", "현재 비밀번호가 일치하지 않습니다.");
            return "public/mypage_edit";
        }

        //이메일 필수 검증
        if (inputEmail.isBlank()) {
            model.addAttribute("user", loggedInUser);
            model.addAttribute("error", "이메일을 입력해주세요.");
            return "public/mypage_edit";
        }

        boolean emailChanged = !Objects.equals(inputEmail, normalize(loggedInUser.getEmail()));
        boolean addressChanged = !Objects.equals(inputAddress, normalize(loggedInUser.getAddress()));

        boolean passwordChangeRequested =
                !inputNewPassword.isBlank() || !inputNewPasswordConfirm.isBlank();

        boolean anyChangeRequested =
                emailChanged || addressChanged || passwordChangeRequested;

        //변경된 수정사항이 없을 때
        if (!anyChangeRequested) {
            model.addAttribute("user", loggedInUser);
            model.addAttribute("error", "변경된 정보가 없습니다.");
            return "public/mypage_edit";
        }

        //새 비밀번호 변경 시 검증
        if (passwordChangeRequested) {

            if (inputNewPassword.isBlank()) {
                model.addAttribute("user", loggedInUser);
                model.addAttribute("error", "새 비밀번호를 입력해주세요.");
                return "public/mypage_edit";
            }

            if (inputNewPasswordConfirm.isBlank()) {
                model.addAttribute("user", loggedInUser);
                model.addAttribute("error", "새 비밀번호 확인을 입력해주세요.");
                return "public/mypage_edit";
            }

            if (!inputNewPassword.equals(inputNewPasswordConfirm)) {
                model.addAttribute("user", loggedInUser);
                model.addAttribute("error", "새 비밀번호가 일치하지 않습니다.");
                return "public/mypage_edit";
            }

            loggedInUser.setPassword(inputNewPassword);
        }

        //이메일/주소 반영
        loggedInUser.setEmail(inputEmail);
        loggedInUser.setAddress(inputAddress);

        if (userService.updateProfile(loggedInUser)) {
            session.setAttribute("user", loggedInUser);
            redirectAttributes.addFlashAttribute("message", "수정이 완료되었습니다.");
            return "redirect:/mypage";
        } else {
            model.addAttribute("user", loggedInUser);
            model.addAttribute("error", "정보 변경에 실패했습니다.");
            return "public/mypage_edit";
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    //회원 탈퇴 처리
    @PostMapping("/mypage/leave")
    public String processLeave(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (userService.leave(loggedInUser.getId())) {
            session.invalidate();
            redirectAttributes.addFlashAttribute("message", "탈퇴되었습니다.");
            return "redirect:/";
        } else {
            model.addAttribute("error", "회원 탈퇴 중 오류가 발생했습니다.");
            return "public/mypage";
        }
    }

    // 비밀번호 찾기 페이지 이동
    @GetMapping("/reset_pw")
    public String resetPasswordPage(HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/mypage";
        }
        return "public/reset_pw";
    }

    // 비밀번호 찾기(임시 비밀번호 화면 출력)
    @PostMapping("/reset_pw")
    public String processResetPassword(@RequestParam String username,
                                      @RequestParam String email,
                                      Model model) {
        String inputUsername = normalize(username);
        String inputEmail = normalize(email);

        if (inputUsername.isBlank() || inputEmail.isBlank()) {
            model.addAttribute("error", "아이디와 이메일을 모두 입력해주세요.");
            return "public/reset_pw";
        }

        String tempPassword = userService.resetPassword(inputUsername, inputEmail);

        if (tempPassword != null) {
            model.addAttribute("tempPassword", tempPassword);
            model.addAttribute("message", "임시 비밀번호가 발급되었습니다. 로그인 후 반드시 변경해주세요.");
        } else {
            model.addAttribute("error", "일치하는 회원 정보가 없습니다.");
        }

        return "public/reset_pw";
    }
}
