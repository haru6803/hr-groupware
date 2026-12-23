package com.practice.practice02.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.repository.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service //데이터 조회를 통해 인증을 하기 때문에 서비스 레이어가 적절
@RequiredArgsConstructor  
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository; 

    @Override
    public UserDetails loadUserByUsername(String empNum) throws UsernameNotFoundException{
        // 함수의 파라미터 이름은 empNum
        // 이 말은 클라이언트가 전송한 아이디 값의 변수명이  empNum이어야 한다.
        // epmNum으로 employees 테이블에서 데이터를 가져와야 한다.
        // 누굴 의존하나? UsersRepository클래스

        UsersVO usersvo = usersRepository.findByEmpNum(empNum);
        if(usersvo == null){
            //예외 발생
            throw new UsernameNotFoundException("존재하지 않는 사용자"+empNum);
        }


        //중요한 것.. 로그인 사람의 정보를 세션에 보관한다.
        //empNum과 비밀번호까지 성공했다면 로그인한 정보를 서버의 기억공간(세션)에 저장하고
        //필요할 때 마다 세션에서 로그인한 사람의 정보를 가져갈 수 있다.

        return User.withUsername(usersvo.getEmpNum())
                .password(usersvo.getPassword())
                .roles(usersvo.getRole() != null ? usersvo.getRole() : "USER")
                .build();

                //이 코드는 이 정보로 인증을 마무리 하는 코드
                //만약 비밀번호가 같으면 다음으로 진행
                //비밀번호가 다르면 실패판정.. failureUrl로 이동시켜버림

                //즉 데이터베이스에서 조회한 결과를 User라는 객체로 만들어버리면
                //스프링 시큐리티가 알아서 비밀번호를 검증하고 이 정보를 세션에 저장한다.
                //세션이란 ?? 서버가 기억하는 저장소..


    }  
    
    
    
}
