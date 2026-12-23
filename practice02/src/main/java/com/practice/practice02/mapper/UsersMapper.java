package com.practice.practice02.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.practice.practice02.VO.UsersVO;

@Mapper 
public interface UsersMapper {
     public void insertOne(UsersVO udto);

    // 사번으로 회원 1명 조회
    public UsersVO selectOne(String empNum);

    // 전체 회원 조회
    List<UsersVO> selectAllUsers();

    


public void updatePassword(@Param("empNum") String empNum, 
@Param("password") String password);



// 전자결재 결재선 지정 시 선택한 부서(dept)의 사원 목록 조회
List<UsersVO> selectUsersByDept(@Param("dept") String dept);

    
}
