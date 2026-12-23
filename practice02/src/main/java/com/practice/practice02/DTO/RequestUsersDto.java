package com.practice.practice02.DTO;

import lombok.Data;

@Data 
public class RequestUsersDto {
    private String empNum;
    private String username;
    private String password;
    private String tel;
    private String email;
    
    private String position;
    private String dept;
    
}
