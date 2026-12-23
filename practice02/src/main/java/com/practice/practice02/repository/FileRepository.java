package com.practice.practice02.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.practice.practice02.VO.FileVO;
import com.practice.practice02.mapper.FileMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class FileRepository {

    private final FileMapper fileMapper;

    public void insertFile(FileVO filevo){
        fileMapper.insertFile(filevo);
    }

    public List<FileVO> selectFilesByBoardId(Integer boardId){
        return fileMapper.selectFilesByBoardId(boardId);
    }
    
}
