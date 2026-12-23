package com.practice.practice02.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.practice.practice02.DTO.RequestBoardDto;
import com.practice.practice02.DTO.ResponseBoardDto;
import com.practice.practice02.VO.BoardVO;

@Mapper 
public interface BoardMapper {

    //Mapper로 작성된 쿼리문과 Mapper 클래스에 메서드명을 맵핑하여 CRUD 작업을 수행
    //작성법 암기

    // void : 쿼리문 실행 후 리턴 받을 결과값과 매칭
    // insert : xml에서 작성된 쿼리와 맵핑
    // parameter : xml에서 작성된 쿼리의 파라미터와 맵핑.

    public void insert(BoardVO idto);

    // findAll 메서드는 xml 쿼리에게 변수 2개를 전달해야 한다.(offset, size)
    // xml과 맵핑하기 위해  @Param으로 적어줘야 한다..
    // hashmap으로 변환하여 mapper.xml에게 전달
    // mybatis 이정도로 쿼리문을 매핑하여 완성하고 쿼리문을 실행하고 결과값을 리턴

    public List<BoardVO> findAll(@Param("offset") int offset, 
    @Param("size") int size);


    //전체글 가져오기
    public int getTotal();

    // 새 게시글을 MariaDB에 저장하는 매퍼 메서드
    public void createBoard(RequestBoardDto bdto);

    // 글쓰기 후 프론트 목록에서 바로 확인하기 위해 게시글 목록을 조회하는 매퍼 메서드
    public List<ResponseBoardDto> getBoardList();

    // 사번(empNum)으로 게시글 조회
    public ResponseBoardDto getBoardByEmpNum(String empNum);

    // 게시글 번호(id)로 게시글 1건 조회
    public BoardVO getBoardById(int id);

    // 게시글 수정 매퍼 메서드
    public void updateBoard(RequestBoardDto bdtd);

    // 게시글 삭제 매퍼 메서드
    public void deleteBoard(int id);
    
}
