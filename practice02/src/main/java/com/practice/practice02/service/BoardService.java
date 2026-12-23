package com.practice.practice02.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.practice.practice02.DTO.RequestBoardDto;
import com.practice.practice02.DTO.ResponseBoardDto;

public interface BoardService {

    //메서드를 정의 하는 기준.. 메서드명은 어떤 서비스인가?
    //매개변수는 .. 컨트롤러에서 넘겨주는 데이터를 받겠다..
    //리턴타입은 .. 컨트롤러에게 넘겨주는 결과값을 의미..
    //정리 createBoard는 데이터베이스에 데이터를 저장하는 서비스이다. 
    //이 서비스는 컨트롤러에서 RequestBoardDto객체를 넘겨 줘야 한다.
    //객체를 넘겨 받으며 데이터베이스에 저장하고.. 그 결과값은 리턴하지 않는다.
    public void createBoard(RequestBoardDto bdto, List<MultipartFile> files);  //인터페이스는 메서드 정의


    public int getTotal(); // 전체 게시물 수를 가져오는 메서드

    // 글 작성 후 프론트 목록 화면에 뿌려줄 게시글 리스트를 가져오는 메서드
    public List<ResponseBoardDto> getBoardList();

    //사번(empNum)으로 게시글 1건 상세 조회
    //public ResponseBoardDto getBoardByEmpNum(String empNum);

    //게시글 번호(id)로 게시글 1건 조회
    public ResponseBoardDto getBoardById(int id);

    //게시글 수정 메서드 선언
    public void updateBoard(RequestBoardDto bdto);

    //게시글 삭제 메서드 선언
    public void deleteBoard(int id);

    // 페이징 조회 메서드 선언
    public List<ResponseBoardDto> findAll(int offset, int size); 
    
    

}
