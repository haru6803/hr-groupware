package com.practice.practice02.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.practice.practice02.DTO.RequestUsersDto;
import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.service.UsersService;

import lombok.RequiredArgsConstructor;



@Controller
@RequiredArgsConstructor
@RequestMapping("/users")   
public class UsersController {

    private  final UsersService usersService;
    @GetMapping("/login")
    public String login() {
        return "login/login";
    }

    @GetMapping("/join")
    public String joinForm() {
    return "user-form"; // templates/user-form.html을 렌더링
    }

    // 회원 상세 화면(user-detail.html) 진입 및 데이터 전달 확인용 GET 메서드
    @GetMapping("/detail")
    public String userDetail(@RequestParam(name = "empNum", required = false) 
    String empNum, Model model) {
    // 실제 DB에서 empNum에 해당하는 회원 조회
    UsersVO uservo = usersService.getUserByEmpNum(empNum);

    // user-detail.html의 th:if="${user != null}", ${user.username} 등과 매칭
    model.addAttribute("user", uservo);
    return "user-detail";

    
    }

    @GetMapping("")
    public String userList(Model model) {

        //UserService에 전체 회원 조회 메서드를 만들어 호출한다.
        List<UsersVO> uservo = usersService.getAllUsers();

        //목록 화면(예: user-list.html)에서 사용할 이름으로 Model에 담는다. 
        model.addAttribute("users",uservo);


        return "user-list";
    }
    



    
    @PostMapping("/join")
    public String joinUser(@ModelAttribute RequestUsersDto udto) {
        //역할 정해보기 : 클라이언트의 요청을 받고, 파라미터도 받고
        //              이메일이 있는지 확인하고 이메일이 있다면 저장 요청

        //스프링에서 제공하는 유효성검사 기능을 써보자
        //email 여부 확인 .. 유효성검사 기능 추가 .. 유효성 기준은 이메일은 반드시 입력.비밀번호 길이 기준.
        if(!udto.getEmail().equals("")){
            //서비스 단에 저장 요청
            // 테스트로 정보를 출력해보자
            if(udto.getPassword().length() < 4){
                System.out.println("log "+udto.getUsername()+"님이 등록요청하였으나 비밀번호 기준 길이 미달");
            }

            //여기가 실행된다면 유효성 체크가 완료된 상태
            //서브스단에..  boardService 가 있다..이 서브에게 회원 가입해 달라는 요청을 ?
            //하면 안된다. baordService의 역할은 게시판 서비스
            usersService.joinUser(udto);
        

        
        
         }else{
            System.out.println("log"+udto.getUsername()+"님이 등록요청했으나 이메일 누락");
         }
    
    return "redirect:/";

    // 회원가입 입력 폼(user-form.html)을 화면에 띄우기 위한 GET 요청 처리
   

    
    }
}