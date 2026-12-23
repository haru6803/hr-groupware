package com.practice.practice02.VO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//역할 : VO 서비스단에서 xml까지 값을 표현하는 객체. (with 테이블 컬럼)
@Data
@Builder // 객체를 생성하는 어노테이션
@NoArgsConstructor // 생성자의 매개변수 없이도 객체를 만들어 준다.
@AllArgsConstructor //생성자의 매개변수가 모든 필드로 입력된 후 객체를 만들어준다.  
public class UsersVO {
    private String empNum;
    private String username;
    private String password;
    private String tel;
    private String email;
    
    private String position;
    private String dept;
    
    private String role;
    
}
