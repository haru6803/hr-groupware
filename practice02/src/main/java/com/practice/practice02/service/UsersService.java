package com.practice.practice02.service;

import java.util.List;

import com.practice.practice02.DTO.RequestUsersDto;
import com.practice.practice02.VO.UsersVO;

public interface UsersService {


    public void joinUser(RequestUsersDto udto);

    //직원 전체 보기
    List<UsersVO> getAllUsers();

    //사번으로 직원 조회 (선언)
    UsersVO getUserByEmpNum(String empNum);

    
}
