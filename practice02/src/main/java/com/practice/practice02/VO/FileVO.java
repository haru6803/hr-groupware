package com.practice.practice02.VO;
import lombok.Data;

@Data
public class FileVO {

    private Integer id;           // 파일 PK  중요.. 게시글이 저장 후 id값 반환해서 사용
    private Integer boardId;      // 게시글 ID (FK)
    private String originalName;  // 원본 파일명
    private String savedName;     // 실제 저장 파일명
    private String savedPath;     // 저장 경로
    private Long size;            // 파일 크기
    private String extension;     // 확장자

    
}
