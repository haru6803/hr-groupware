package com.practice.practice02.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.practice.practice02.DTO.RequestBoardDto;
import com.practice.practice02.DTO.ResponseBoardDto;
import com.practice.practice02.VO.BoardVO;
import com.practice.practice02.mapper.BoardMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor  
public class BoardRepository {
    private final BoardMapper boardMapper;

        public int getTotal(){
        return boardMapper.getTotal();
    }

    // 서비스로부터 받은 bdto를 매퍼로 넘겨 DB에 저장
    public void createBoard(RequestBoardDto bdto) {
        boardMapper.createBoard(bdto);
    }

    // DB에 저장된 게시글 목록을 조회해 서비스로 반환
    public List<ResponseBoardDto> getBoardList() {
        return boardMapper.getBoardList();
    }

    //사번(empNum)으로 게시글 조회해 서비스로 반환
    public ResponseBoardDto getBoardByEmpNum(String empNum) {
        return boardMapper.getBoardByEmpNum(empNum);
    }

    // 게시글 번호(id)로 게시글 1건 조회해 서비스로 반환
    public BoardVO getBoardById(int id){
        return boardMapper.getBoardById(id);
    }

    // 서비스로부터 받은 bdto를 매퍼로 넘겨 게시글 수정
    public void updateBoard(RequestBoardDto bdto){
        boardMapper.updateBoard(bdto);
    }

    //게시글 번호(id)를 매퍼로 넘겨 게시글 삭제
    public void deleteBoard(int id){
        boardMapper.deleteBoard(id);
    }

    //메서드 정의시 2개정도 고려
    //1. 서비스단이 무엇인가 넘겨주는가? 파라미터 & 매개변수 관련
    //2. 리포지토리에서 처리한 결과값을 서비스에 넘겨줘야 하나? 리턴 타입
    //지금 정의하는 컨셉은 클라이언트가 글을 작성해서 서버에 전송
    //서버의 컨트롤러가 dto로 글을 받음. > 서비스단은 리포지토리에게 데이터 저장하라고 넘김

    public void insert(BoardVO idto){
        boardMapper.insert(idto);
        //리턴은 하지 않겠어.. 왜냐면 나는 데이터베이스 삽입 작업이 완료되면 굳이 결과값을
        //넘기지 않아도 된다고 생각해!
    }

    public List<BoardVO> findAll(int offset, int size){
        return boardMapper.findAll(offset, size);
    }
    
}
