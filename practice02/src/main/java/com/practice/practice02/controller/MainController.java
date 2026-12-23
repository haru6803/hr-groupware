package com.practice.practice02.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.service.UsersService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor 
public class MainController {

    // 로그인한 계정의 이름과 직급 등을 조회하기 위한 UsersService 주입
    private final UsersService usersService;

    @GetMapping("/")
     public String home(Principal principal, Model model) {
        //로그인 상태일 때 사번(principal.getName())으로 DB 회원 정보 조회 후 모델에 전달
        if (principal != null){
            String loginEmpNum = principal.getName();
            UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);
            model.addAttribute("loginUser", loginUser);
        }   
        return "index";
    }
    
}
