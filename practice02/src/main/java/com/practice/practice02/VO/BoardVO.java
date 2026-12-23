package com.practice.practice02.VO;

import lombok.Data;

//필드명 작성시 테이블의 컬럼명을 생각하며 작성
//관련 테이블은 board
@Data 
public class BoardVO {
    private int id;
    private String empNum;
    private String typeName;
    private String pass;
    private String title;
    private String userName;
    private String createdAt;
    private String content;
    
    
}
