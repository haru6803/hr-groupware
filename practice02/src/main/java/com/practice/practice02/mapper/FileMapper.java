package com.practice.practice02.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.practice.practice02.VO.FileVO;

@Mapper
public interface FileMapper {

    
    public void insertFile(FileVO filevo);

    public List<FileVO> selectFilesByBoardId(int boardId);
    
}
