package com.practice.practice02.DTO;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString   
public class RequestBoardDto {
    int id;
    private String empNum;
    private String typeName;
    private String userName;
    private String pass;
    private String title;
    private String content; 
    
}
