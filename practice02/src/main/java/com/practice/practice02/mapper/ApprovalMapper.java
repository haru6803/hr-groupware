package com.practice.practice02.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.practice.practice02.DTO.ResponseApprovalDetailDto;
import com.practice.practice02.DTO.ResponseApprovalDto;
import com.practice.practice02.VO.ApprovalDocVO;


/**
 *  전자결재 문서(approval_doc) 및 결재선(approval_line) DB 처리를 위한
 *  MyBatis 맵퍼 인터페이스
 */

@Mapper
public interface ApprovalMapper {

    /**
     * 기안 문서 본체(approval_doc) 1건 등록
     *  - doc_status('PENDIMG')와 created_at(current_timestamp())는 DB 기본값 활용
     *  - 등록 후 생성된 doc_id를 vo.docId에 채워서 반환
     * 
     *  -@param : docVO 기안 문서 정보 (drafterEmpNum, docType, title, content, docId)
     *  -@return : 영향받은 행의 수
     */

    int insertApprovalDoc(ApprovalDocVO docVO);


    /**
     * 결재선 단계(approval_line) 1건 등록
     *  - line_status(WAITING'), comment(NULL), approved_at(NULL)은 기본값/NULL 사용
     * 
     *  - @param : docId (기안 문서 번호... approval_doc.doc_id)
     *  - @param : approverEmpNum (결재자 사번... employees.emp_num)
     *  - @param : stepOrder (결재 순서... 1부터 시작)
     *  - @return : 영향받은 행의 수
     * 
     */

int insertApprovalLine(
    @Param("docId") Long docId,
    @Param("approverEmpNum") String approverEmpNum,
    @Param("stepOrder") int stepOrder

);
    
// 내 결재함 목록 조회 (로그인 사번이 결재자로 지정된 건)

/**
 * @param : empNum 로그인한 사번 (employees.emp_num/ approval_line.approver_emp_num)
 * @return : 결재함 조회 결과 목록
 */

List<ResponseApprovalDto> selectApprovalBox(@Param("empNum") String empNum);

// 내 기안함 목록 조회 (로그인 사번이 기안자로 등록된 문서)

/**
 * @param : empNum  로그인한 사번(employees.emp_num / approval_doc.drafter_emp_num)
 * @return : 기안함 조회 결과 목록
 */

List<ResponseApprovalDto> selectDraftBox(@Param("empNum") String empNum);


// 기안 문서 단건 상세 조회
ResponseApprovalDetailDto selectApprovalDocDetail(@Param("docId") Long docId);

// 해당 문서 전체 결재선 목록 조회(결재 순서 오름차순)
List<ResponseApprovalDetailDto.ResponseAlDto> 
selectApprovalLinesByDocId(@Param("docId") Long docId);


// 해당 문서 결재선 단건 처리(승인 & 반려, 의견, 결재일시 업데이트)

int updateApprovalLineStatus(
        @Param("lineId") Long lineId,
        @Param("lineStatus") String lineStatus,
        @Param("comment") String comment
);


// 기안 문서 전체 상태 업데이트(진행 중 -> 승인/반려)

int updateApprovalDocStatus(
        @Param("docId") Long docId,
        @Param("docStatus") String docStatus
);


// 참조자 1건 등록
int insertApprovalReference(
        @Param("docId") Long docId,
        @Param("refEmpNum") String refEmpNum,
        @Param("refType") String refType,
        @Param("addedByEmpNum") String addedByEmpNum
);


// 해당 문서의 참조자 목록 조회 (상세 화면용)
List<ResponseApprovalDetailDto.ResponseRefDto>
selectReferencesByDocId(@Param("docId") Long docId);

// 내 참조함 목록 조회(로그인 사번이 참조자로 지정된 문서)
List<ResponseApprovalDto> selectReferenceBox(@Param("empNum") String empNum);

// 참조 문서 읽음 처리
int updateReferenceReadStatus(
        @Param("docId") Long docId,
        @Param("refEmpNum") String refEmpNum
);


// 결재선 단건 전결 처리 (의견/전결사유/전결여부/결재일시 업데이트)
int updateApprovalLineProxy(
        @Param("lineId") Long lineId,
        @Param("comment") String comment,
        @Param("proxyReason") String proxyReason
);


// 기안 문서 전결 종결 상태 업데이트
int updateApprovalDocProxyApproved(
        @Param("docId") Long docId,
        @Param("docStatus") String docStatus,
        @Param("isProxyApproved") int isProxyApproved

);


// 중복 제약 조건
List<String> selectExistingRefEmpNums(
        @Param("docId") Long docId,
        @Param("empNums") List<String> empNums
);


// 상신 확정 시 참조자 상태 일괄 전환
int updateReferenceStatusByDocId(
        @Param("docId") Long docId,
        @Param("refStatus") String refStatus
); 




    
} 
