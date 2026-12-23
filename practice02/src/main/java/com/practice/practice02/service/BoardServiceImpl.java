package com.practice.practice02.service;


import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.practice.practice02.util.FileUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.practice.practice02.DTO.RequestBoardDto;
import com.practice.practice02.DTO.ResponseBoardDto;
import com.practice.practice02.VO.BoardVO;
import com.practice.practice02.VO.FileVO;

import com.practice.practice02.repository.BoardRepository;
import com.practice.practice02.repository.FileRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class BoardServiceImpl implements BoardService {

    
    private final BoardRepository boardrep;
    private final FileUtils fileutils;
    private final FileRepository fileRepository;

    // 게시판 비밀번호 암호화를 위한 PasswordEncoder Bean 주입
    private final PasswordEncoder passwordEncoder;

   
    @Override
    public void createBoard(RequestBoardDto bdto, List<MultipartFile> files) {
     //컨트롤러로 부터 DTO 를 받고.. 얘는 데이터 베이스 작업을 위해 VO를 만들어서 리포지토리에게 콜
     System.out.println("서비스디버깅 : " + bdto.toString());
     
     //DTO로 받아서 VO로 만들어서 저장하겠다.
     //스프링은 객체를 스프링이 만들어 관리. 
     //VO는 개발자가 만들었음. 그래서 VO는 개발자가 관리 주체가 되어도 무관


     BoardVO boardvo = new BoardVO();
     boardvo.setEmpNum(bdto.getEmpNum());
     boardvo.setTypeName(bdto.getTypeName());
     boardvo.setUserName(bdto.getUserName());
     boardvo.setTitle(bdto.getTitle());
     boardvo.setContent(bdto.getContent());

     // 비밀번호 값이 있을 때 암호화 후 String 타입인 BoardVO.pass에 저장
     
     if(bdto.getPass() != null && !bdto.getPass().trim().isEmpty()){
        String encodedPass = passwordEncoder.encode(bdto.getPass());
        boardvo.setPass(encodedPass);
     }
     
     //게시글 저장
     boardrep.insert(boardvo);
     if(files != null && !files.isEmpty()){ //첨부파일이 있다면  file_info 테이블에 저장해
        for(MultipartFile file : files){
            if(file == null || file.isEmpty() || file.getOriginalFilename() ==null ||
                file.getOriginalFilename().isBlank()){
                    continue;
                }
            String fullPath = fileutils.saveFile(file);
            
            

            FileVO filevo = new FileVO();
            filevo.setBoardId(boardvo.getId());
            filevo.setOriginalName(file.getOriginalFilename());
            filevo.setSavedPath(fullPath);
            filevo.setSavedName(Paths.get(fullPath).getFileName().toString());
            filevo.setExtension(fileutils.getExtension(file.getOriginalFilename()));
            filevo.setSize(file.getSize());
            fileRepository.insertFile(filevo);

                
        }

     }
    }


    @Override
    public List<ResponseBoardDto> findAll(int offset, int size){

        List<BoardVO> boardList= boardrep.findAll(offset, size);

        //List<ResponseBoardDto> 타입으로 컨트롤러에게 응답해야 한다.
        List<ResponseBoardDto> responses = new ArrayList<>();
        for(BoardVO board : boardList){
            ResponseBoardDto t = new ResponseBoardDto();
            t.setId(board.getId());
            t.setContent(board.getContent());
            t.setTitle(board.getTitle());
            t.setTypeName(board.getTypeName());
            t.setUserName(board.getUserName());
            responses.add(t);

        }
        return responses;

    }


    @Override
    public int getTotal() {
     return boardrep.getTotal();
  }

    @Override
    public List<ResponseBoardDto> getBoardList() {
        // 리포지토리에서 조회한 게시글 목록을 컨트롤러로 반환
        return boardrep.getBoardList();
    }

 /*    
   @Override
    public ResponseBoardDto getBoardByEmpNum(String empNum) {
    ResponseBoardDto bdto = boardrep.getBoardByEmpNum(empNum);
    if (bdto == null) {
        return null;
        }

     //해당 게시글(id)에 연결된 첨부파일 목록 조회 후 세팅
     List<FileVO> fileList = fileRepository.selectFilesByBoardId(bdto.getId());
     bdto.setFileList(fileList);   

    return bdto;
    }
    */

    // 게시글 번호(id)로 게시글 1건 조회
    @Override
    public ResponseBoardDto getBoardById(int id){

        //1. 글의 정보 가져오기
        BoardVO boardvo = boardrep.getBoardById(id);
        if(boardvo ==null){
            return null;
        }

        //2. 첨부파일 가져오기
        List<FileVO> fileList = fileRepository.selectFilesByBoardId(id);
        ResponseBoardDto responsedto = new ResponseBoardDto();
        responsedto.setId(id);
        responsedto.setEmpNum(boardvo.getEmpNum());
        responsedto.setContent(boardvo.getContent());
        responsedto.setTitle(boardvo.getTitle());
        responsedto.setTypeName(boardvo.getTypeName());
        responsedto.setUserName(boardvo.getUserName());
        responsedto.setCreatedAt(boardvo.getCreatedAt());
        responsedto.setFileList(fileList);
        
        return responsedto;

    }
    
     



    // 리포지토리로 수정 요청 전달
    @Override 
    public void updateBoard(RequestBoardDto bdto){
        boardrep.updateBoard(bdto);
    }

    // 리포지토리로 삭제 요청 전달
    @Override
    public void deleteBoard(int id){
        boardrep.deleteBoard(id);
    }
    
   

    
}
