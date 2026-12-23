package com.practice.practice02.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.practice.practice02.DTO.RequestUsersDto;
import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.repository.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor  
public class UsersServiceImpl implements UsersService {

    //의존한다. 객체의 주소가 필요하다. 주소 저장을 위해 DI 사용
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
   

 

    @Override
    public void joinUser(RequestUsersDto udto) {
        // 컨트롤러가 회원가입을 요청했다.
        // 이미 등록된 사람인지 체크 한 후에 저장해주는 역할.
        // 나중에 이미 등록된 사람인지 체크하는 디비 작업 추가 기능.
        // 지금은 저장만 해본다.
        // 이 서비스는 board랑 users 테이블 중 users에게 작업을 시켜야 한다.

        // 스프링 시큐리티 도입
        // 기존시스템에서 평문으로 된 비밀번호는 암호화 시켜야 하고 사용자는 role 부여 추가
        // udto.setPassword(passwordEncoder.encode(udto.getPassword()));
        // usersRepository. insert(udto);
        // 구시대 유물.. new로 객체 만들고 세터를 통해 입력해보자

        /*
        
        UsersVO uservo = new UsersVO();
        uservo.setEmail(udto.getEmail());
        
        */

        //스프링에서는 builder를 이용해 객체를 만든다. 구시대 유물은 필드명이 바로 안보임.
        //처음이라 role을 USER
        //프로젝트를 할 땐 관리자는 ADMIN, 일반 회원은 USER로 구분하자.

        String usersRole="USER"; //if문 도입해서 권한 다르게 튜닝
        UsersVO uservo = UsersVO.builder()
                         .empNum(udto.getEmpNum())
                         .username(udto.getUsername())
                         .password(passwordEncoder.encode(udto.getPassword()))
                         .tel(udto.getTel())
                         .email(udto.getEmail())
                         .position(udto.getPosition())
                         .dept(udto.getDept())
                         .role(usersRole)
                         .build();


        usersRepository.insert(uservo);
        
    }

    @Override
    public UsersVO getUserByEmpNum(String empNum) {
    // 리포지토리에서 DB 조회 후 컨트롤러로 반환 (새로 추가)
    return usersRepository.findByEmpNum(empNum);
    }

    @Override
    public List<UsersVO> getAllUsers(){
        // DB에서 전체 회원 목록을 조회해서 컨트롤러로 전달
       return usersRepository.selectAllUsers();
    } 
    
}
