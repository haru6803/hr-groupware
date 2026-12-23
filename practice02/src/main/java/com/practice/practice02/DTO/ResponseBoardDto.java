package com.practice.practice02.DTO;

import java.util.List;

import com.practice.practice02.VO.FileVO;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString   
public class ResponseBoardDto {
    private int id;
    private String empNum;
    private String typeName;
    private String title;
    private String userName;
    private String content;
    private String inDate;
    private String createdAt;
    private List<FileVO> fileList;  
    
}
