package com.practice.practice02.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.mapper.UsersMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor  
public class UsersRepository {

    private final UsersMapper usersMapper;

    //서비스 단에서 호출한다.
    //void : 서비스 단에게 리턴할 것을 의미
    //파라미터는 서비스 단으로부터 받아야 하는 값을 의미

    public void insert(UsersVO udto){

        //디비 작업을 해야한다. 우리가 도입한 기술은 mybatis.
        //mapper 작업과 xml 작업을 하면 된다.
        usersMapper.insertOne(udto);
    }

    // 사번으로 회원 1명 조회 
    public UsersVO findByEmpNum(String empNum) {
        return usersMapper.selectOne(empNum);
    }

    public List<UsersVO> selectAllUsers() {
        // Repository -> Mapper 호출
        return usersMapper.selectAllUsers();
    }

    public void updatePassword(String empNum, String password){
        usersMapper.updatePassword(empNum, password);
    }

}
