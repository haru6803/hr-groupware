package com.practice.practice02.service;

import java.util.List;

import com.practice.practice02.DTO.ResponseApprovalDetailDto;
import com.practice.practice02.DTO.ResponseApprovalDto;
import com.practice.practice02.VO.ApprovalDocVO;

/**
 *  ApprovalService
 *  전자결재 비지니스 로직 규격을 정의하는 서비스 인터페이스
 *  (Controller는 구체적인 DB/트랜잭션 구현 디테일을 몰라도 이 메서드를 호출할 수 있음)
 */

public interface  ApprovalService {

    /**
     * 기안 문서 상신 처리(문서 등록 + 결재선 순차 등록)
     * 
     * @param : docVO   --- 기안 문서 정보(등록 후 docVO.getDocId()에 생성된 PK가 채워짐)
     * @param : approverEmpNum  --- 결재 순서대로 정렬된 결재자 사번 목록
     * @return : 생성된 기안 문서 번호(docId)
      
    */

    Long submitApproval(ApprovalDocVO docVO, List<String> approverEmpNum);

    //내 결재함 목록 조회
    List<ResponseApprovalDto> getApprovalBox(String empNum);

    //내 기안함 목록 조회
    List<ResponseApprovalDto> getDraftBox(String empNum);

    //기안 문서 상세 조회 (문서 본문 + 결재선 목록)
    ResponseApprovalDetailDto getApprovalDetail(Long docId);

    // 승인 및 반려 처리
    void processApproval
    (Long docId, String approverEmpNum, String action, String comment);

    // 회수 (기안자가 PENDING 또는 REJECTED 상태인 문서를 WITHDRAWN으로 회수 처리)
    void withdrawApproval(Long docId, String drafterEmpNum);

    // 재기안 기능 : 기존(REJECTED/WITHDRAWN) 문서의 결재선을 유지한 채 새 문서로 상신
    Long resubmitApproval(Long sourceDocId, String drafterEmpNum, ApprovalDocVO newDocVO);


    // 내 참조함 목록 조회
    List<ResponseApprovalDto> getReferenceBox(String empNum);

    // 문서 상세 조회(로그인 사용자 기준 조회 + 참조자 최초 읽음 처리)
    // 매서드 오버로드
    ResponseApprovalDetailDto getApprovalDetail(Long docId, String viewerEmpNum);

    // 상신 시 참조자 목록 등록
    void registerReferences(Long docId, String addedByEmpNum, List<String> refEmpNums);

    // 전결 처리 (현재 차례 결재선 전결 + 문서 APPROVED/전결 플래그 종결)
    void processProxyApproval(Long docId, String approverEmpNum, String proxyReason);


    
}
