package com.practice.practice02.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.practice.practice02.DTO.ResponseApprovalDetailDto;
import com.practice.practice02.DTO.ResponseApprovalDto;
import com.practice.practice02.VO.ApprovalDocVO;
import com.practice.practice02.mapper.ApprovalMapper;

import lombok.RequiredArgsConstructor;

/**
 * 
 * ApprovalServiceImpl
 * 전자결재 비지니스 흐름을 조율하는 서비스 구현체
 *  - Mapper를 조합해 '기안서 저장 -> 생성된 docId 확보 -> 결재선 순차 저장' 흐름 완성
 *  - @Transactional: 이것을 통해 중간 실패 시 전체 상신 작업을 롤백
 */

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    //실제 SQL 실행을 맡은 Mapper 주입 (Lombok @RequiredArgsConstructor가 생성자 주입 처리)
    private final ApprovalMapper approvalMapper;

    /**
     * 기안 상신 전체 흐름 실행
     * [흐름]
     * 1) 결재자가 최소 1명 이상 있는지 기본 검증
     * 2) approval_doc 테이블에 기안문서 INSERT 
     *    -> XML 의 useGeneratedKeys/keyProperty 덕분에 docVO.docId 확보
     * 3)결재자 목록 순서(0부터 시작하는 index)를 바탕으로 stepOrder(1부터 시작)를 부여하며
     *   approval_line INSERT 반복(결재자가 3명이니.. 4명,5명되도 한 행에서 반복문으로 제어하니 괜찮음)
     * 4)생성된 docId 반환
     */
    
    @Override
    @Transactional
    public Long submitApproval(ApprovalDocVO docVO, List<String> approverEmpNum){
        
        // [1단계 : 입력값 검증]
        //  - 결재선 없이 상신되는 것을 막기 위해 비어 있거나 null이면 예외 발생
        //  - (@Transactional 안이므로 이후 DB 작업이 있었다면 함께 롤백됨)

        if(docVO == null){
            throw new IllegalArgumentException("기안 문서 정보가 비어 있습니다.");
        }
        if(approverEmpNum == null || approverEmpNum.isEmpty()){
            throw new IllegalArgumentException("결재자를 1명 이상 선택해야 합니다.");
        }

        // [2단계 : 기안 문서 저장 및 PK(docId) 확보]
        //  - Mapper 호출 전에는 docVO.getDocId()가 null일 수 있지만,
        //    실행 직후 DB의 AUTO_INCREMENT 값이 docVO.Id 필드에 채워짐.

        int docInserted = approvalMapper.insertApprovalDoc(docVO);
        if(docInserted == 0 || docVO.getDocId() == null){
            throw new IllegalStateException("기안 문서 등록에 실패했습니다.");
        }

        // 이후 결재선(approval_line) 테이블에 외래키(doc_id)로 연결할 문서 번호 확보
        Long docId = docVO.getDocId();

        // [3단계: 결재선 단계별 저장]
        // 리스트의 0번째 요소 -> 1차 결재자(stepOrder = 1)
        // 리스트의 1번째 요소 -> 2차 결재자(stepOrder = 2) .. 순으로 저장
        for (int i = 0; i< approverEmpNum.size(); i++){
            String targetEmpNum = approverEmpNum.get(i);
            int stepOrder = i+1;

            // 사번 문자열 양 끝 공백 등 기본 정리
            String cleanEmpNum = targetEmpNum != null ? targetEmpNum.trim() : null;
            if(cleanEmpNum == null || cleanEmpNum.isBlank()){
                throw new IllegalArgumentException(stepOrder + "차 결재자 사번이 입력해야 합니다." );
            }

            int lineInserted = approvalMapper.insertApprovalLine(docId, cleanEmpNum, stepOrder);
            if (lineInserted ==0){
                throw new IllegalStateException(stepOrder + "차 결재선이 비어있습니다.");
            }

        }

        // [4단계: 결과 반환]
        // 상신이 정상 완료된 문서 번호를 돌려주어 Controller가 상세/목록 이동 등에 활용할 수 있게 함

        return docId;

    }


    // [내 결재함 조회]
    // 로그인 사용자 사번(empNum) 기준으로 결재 대상 문서 목록 조회

    @Override
    @Transactional(readOnly = true)
    public List<ResponseApprovalDto> getApprovalBox(String empNum){
        String cleanEmpNum = empNum != null ? empNum.trim() : null;
        if(cleanEmpNum == null || cleanEmpNum.isBlank()){
            throw new IllegalArgumentException("사번 정보가 비어 있습니다.");
        }
        return approvalMapper.selectApprovalBox(cleanEmpNum);
    }

    // [내 기안함 조회]
    // 로그인 사용자 사번(empNum) 기준으로 본인이 기안한 문서 목록 조회

    @Override
    @Transactional(readOnly = true)
    public List<ResponseApprovalDto> getDraftBox(String empNum){

        String cleanEmpNum = empNum != null ? empNum.trim() : null;
        if(cleanEmpNum == null || cleanEmpNum.isBlank()){
            throw new IllegalArgumentException("사번 정보가 비어 있습니다.");

        }

        return approvalMapper.selectDraftBox(cleanEmpNum);
        
    }

    // [기안 문서 상세 조회]
    // 문서 번호(docId) 기준으로 문서 본문과 전체 결재선 목록 조회
    @Override
    @Transactional(readOnly = true)
    public ResponseApprovalDetailDto getApprovalDetail(Long docId){
        if(docId == null){
            throw new IllegalArgumentException("문서 번호가 올바르지 않습니다.");
        }
    
    ResponseApprovalDetailDto detail = approvalMapper.selectApprovalDocDetail(docId);
    
        if(detail == null){
            throw new IllegalArgumentException("존재하지 않는 결재 문서입니다. (문서번호: " + docId + ")");

        }

    List<ResponseApprovalDetailDto.ResponseAlDto> lines = 
    approvalMapper.selectApprovalLinesByDocId(docId);
    detail.setApprovalLines(lines);


    // 상세 조회 시 참조자 목록도 함께 채움.
    List<ResponseApprovalDetailDto.ResponseRefDto> references =
    approvalMapper.selectReferencesByDocId(docId);
    detail.setReferences(references);
    

    
    return detail;

    }


    // 승인 및 반려

    @Override
    @Transactional
    public void processApproval(Long docId, String approverEmpNum, String action, String comment ){

        // [1단계 : 입력값 및 결재 액션 검증]
        if (docId == null){
            throw new IllegalArgumentException("문서 번호가 올바르지 않습니다.");
        }

        String cleanEmpNum = approverEmpNum != null ? approverEmpNum.trim() : null;
        if(cleanEmpNum == null || cleanEmpNum.isBlank()){
            throw new IllegalArgumentException("결재자 사번이 비어 있습니다.");
        }

        String cleanAction = action != null ? action.trim().toUpperCase() : null;
        if (!"APPROVED".equals(cleanAction) && !"REJECTED".equals(cleanAction)){
            throw new IllegalArgumentException("올바르지 않은 결재 처리 구분입니다");
        }
        
        String cleanComment = comment != null ? comment.trim() : null;
        if("REJECTED".equals(cleanAction) && (cleanComment == null || cleanComment.isBlank() )){
           throw new IllegalArgumentException("반려 시 반려 사유를 입력해야 합니다."); 
        }

        // [2단계 : 문서 및 결재선 상태 확인, 현재 결재선 정의]

        // 결재자는 "PENDING"이 아닌 이미 앞에서 "APPROVED" 되었거나 "REJECTED" 된 결재 건에 대해서는
        // 처리하지 않는다.

        ResponseApprovalDetailDto detail = getApprovalDetail(docId);

        
        // 이미 승인된 문서 여부를 먼저 분리해서 안내
        String docStatus = detail.getDocStatus();
        if("APPROVED".equals(docStatus)){
            throw new IllegalStateException("이미 승인된 문서입니다.");
        }

        if("REJECTED".equals(docStatus)){
            throw new IllegalStateException("이미 반려된 문서입니다.");
        }

        if("WITHDRAWN".equals(docStatus)){
            throw new IllegalStateException("회수된 문서입니다.");
        }



        if(!"PENDING".equals(detail.getDocStatus())){
            throw new IllegalStateException("이미 처리가 완료되었거나 진행 중이 아닌 문서입니다.");

        }

        List<ResponseApprovalDetailDto.ResponseAlDto> lines = detail.getApprovalLines();
        if (lines == null || lines.isEmpty()){
            throw new IllegalStateException("결재선 정보가 존재하지 않습니다.");
        }

        //결재 순서(stepOrder) 오름차순 목록에서 'WAITING'인 첫 번째 결재자를 현 차례로 간주

        // For문 까먹을까봐...
        // 우선 ResponseApprovalDetailDto.ResponseAlDto (결재선라인) 타입의 변수 currentLine을 생성만 해놓고 그 값은 null인 상태로 놔둔다.
        // 그 다음에 for문을 돌려서 i(어디까지 반복할지)를 0 부터 line의 크기(결재라인이 3개면 3) 미만으로 범위를 설정하고 (증가식) 
        // 앞서 결재선 리스트를 모아둔 lines에서 i=0 부터 차례대로 하나씩 꺼내서 if절의 조건을 만족할때까지 반복하고(i=0이 조건을 만족 못하면 i=1을 .. 1도 못하면 i=2를..)
        // 조건에 맞는 i값이 들어갔을 때 line 의 현재 i값에 속해있는 결재라인 정보를 null로 두었던 currentLine에 넣고 반복문을 빠져나온다.

        ResponseApprovalDetailDto.ResponseAlDto currentLine = null;
        for(int i = 0; i<lines.size(); i++){
            ResponseApprovalDetailDto.ResponseAlDto line = lines.get(i);
            if("WAITING".equals(line.getLineStatus())){
                currentLine = line;
                break;
            }
        }

        if(currentLine == null){
            throw new IllegalStateException("대기 중인 결재 단계가 없습니다.");
        }

        if(!cleanEmpNum.equals(currentLine.getApproverEmpNum())){
            throw new IllegalStateException("현재 결재 차례가 아닙니다.");
        }

        // [3단계: 현재 결재선으로 상태 업데이트(lineId를 기준으로 가져와 currentLine에 적용 )]

        int lineUpdated = approvalMapper.updateApprovalLineStatus(
                currentLine.getLineId(), cleanAction, cleanComment);
            if(lineUpdated == 0){
                throw new IllegalStateException("결재선 상태 업데이트에 실패했습니다.");
            }
        
        // [4단계: 승인/반려 등 문서 전체 상태 업데이트]
        // - REJECTED: 즉시 문서 반려
        // - APPROVED: 뒤에 남은 결재선이 없으면 최종 승인(APPROVED), 있으면 진행중(PENDING) 유지
        
        if("REJECTED".equals(cleanAction)){
            int docUpdated = approvalMapper.updateApprovalDocStatus(docId, "REJECTED");
            if (docUpdated ==0 ){
                throw new IllegalStateException("문서 반려 업데이트에 실패했습니다.");
            }
        } else{

            //nextApprover 자격 부여

            boolean nextApprover = false;
            Integer currentStep = currentLine.getStepOrder();

            for(int i =0; i<lines.size(); i++){
                ResponseApprovalDetailDto.ResponseAlDto line = lines.get(i);
                if(line.getStepOrder() != null && currentStep != null && line.getStepOrder() > currentStep){
                    nextApprover = true;
                    break;
                }
            }

            if(!nextApprover){
                int docUpdated = approvalMapper.updateApprovalDocStatus(docId, "APPROVED");
                if (docUpdated == 0){
                    throw new IllegalStateException("문서 최종 승인 상태 업데이트에 실패했습니다.");
                }
            }
        }


    }

    // ===== [회수 기능] ====
    // 기안자가 진행 중(PENDING)이거나 반려(REJECTED)된 문서를 WITHDRAWN 상태로 변경
    @Override
    @Transactional
    public void withdrawApproval(Long docId, String drafterEmpNum){

       // [1단계 : 입력값 검증]
       
       if(docId == null){
        throw new IllegalArgumentException("문서 번호가 올바르지 않습니다.");
       }

       String cleanDrafterEmpNum = drafterEmpNum != null ? drafterEmpNum.trim() : null;
       if(cleanDrafterEmpNum == null || cleanDrafterEmpNum.isBlank()){
        throw new IllegalArgumentException("기안자 사번이 비어 있습니다.");
       }

       // [2단계: 문서 존재 여부 및 기안자 본인 여부 확인]
       // getApprovalDetail(docId)는 문서가 없으면 예외를 던지고, 있으면 상세 정보를 반환

       ResponseApprovalDetailDto detail = getApprovalDetail(docId);

       // detail.getDrafterEmpNum()이 null일 수도 있으므로 안전하게 비교
       if (detail.getDrafterEmpNum() == null || !cleanDrafterEmpNum.equals(detail.getDrafterEmpNum().trim())){
            throw new IllegalStateException("본인이 기안한 문서만 회수할 수 있습니다.");
       }

       // [3단계: 회수 가능 상태 자격 부여 및 확인]
       // 진행 중(PENDING)이거나 반려(REJECTED)된 문서만 회수 가능

       String currentDocStatus = detail.getDocStatus();
       boolean canWithdraw = false;

       if("PENDING".equals(currentDocStatus)){
            canWithdraw = true;
       } else if ("REJECTED".equals(currentDocStatus)){
            canWithdraw = true;
       }

       if(!canWithdraw){
         throw new IllegalStateException("진행 중(PENDING)이거나 반려(REJECTED)된 문서만 회수할 수 있습니다.");
       }

       // [4단계 : 문서 상태를 WITHDRAWN으로 업데이트]
       // 기존 updateApprovalDocStatus(docId, docStatus) 쿼리를 그대로 재활용
       
       int docUpdated = approvalMapper.updateApprovalDocStatus(docId, "WITHDRAWN"); 
       if (docUpdated == 0){
        throw new IllegalStateException("문서 회수 상태 업데이트에 실패했습니다.");
       }


    }


    // [재기안 기능]
    // 기존(REJECTED 또는 WITHDRAWN) 문서의 결재자 사번 목록을 순서대로 추출해 새 기안으로 상신

    @Override
    @Transactional
    public Long resubmitApproval(Long sourceDocId, String drafterEmpNum, 
                                 ApprovalDocVO newDocVO){
       // [1단계 : 입력값 검증]
       
       if(sourceDocId == null){
        throw new IllegalArgumentException("원본 문서 번호가 올바르지 않습니다.");
       }

       String cleanDrafterEmpNum = drafterEmpNum != null ? drafterEmpNum.trim() : null;
       if(cleanDrafterEmpNum == null || cleanDrafterEmpNum.isBlank()){
            throw new IllegalArgumentException("기안자 사번이 비어 있습니다.");
       }

       if(newDocVO == null){
        throw new IllegalArgumentException("재기안 문서 정보가 비어 있습니다.");
       }

       // [2단계: 원본 문서 조회 및 기안자 본인 확인]
       // 앞에 있는 getApprovalDetail(Long docId) 매서드 재활용
       ResponseApprovalDetailDto sourceDetail = getApprovalDetail(sourceDocId);

       String sourceDrafter = sourceDetail.getDrafterEmpNum() != null
               ? sourceDetail.getDrafterEmpNum().trim() 
               : null;
        if (sourceDrafter == null || !cleanDrafterEmpNum.equals(sourceDrafter)){
            throw new IllegalStateException("본인이 기안한 문서만 재기안 가능합니다.");
        }
        
        // [3단계: 재기안 가능 상태 확인 (REJECTED 또는 WITHDRAWN)]
        
        String sourceStatus = sourceDetail.getDocStatus();
        if(!"REJECTED".equals(sourceStatus) && !"WITHDRAWN".equals(sourceStatus)){
            throw new IllegalStateException("반려 또는 회수 문서만 재기안 가능합니다.");
        }

        // [4단계: 원본 결재선 목록에서 결재자 사번 순서대로 추출]
        List<ResponseApprovalDetailDto.ResponseAlDto> sourceLines 
         = sourceDetail.getApprovalLines();
         if(sourceLines == null || sourceLines.isEmpty()){
            throw new IllegalStateException("원본 결재선 정보가 존재하지 않습니다.");
         }

         List<String> approverEmpNums = new java.util.ArrayList<>();

         for(int i=0; i < sourceLines.size(); i++){
         ResponseApprovalDetailDto.ResponseAlDto line = sourceLines.get(i);

         String empNum = line.getApproverEmpNum() != null ? line.getApproverEmpNum().trim() : null;
         if(empNum != null && !empNum.isBlank()){
            approverEmpNums.add(empNum);
            } 
        

         }   
         
         if (approverEmpNums.isEmpty()){
            throw new IllegalStateException("재기안할 결재자 정보가 없습니다.");
         }


         // [5단계 : 로그인한 기안자 사번 세팅 후 새 문서로 상신]
         // submitApproval(ApprovalDocVO docVO, List<String> approverEmpNum) 매서드를 재활용

        newDocVO.setDrafterEmpNum(cleanDrafterEmpNum);
        return submitApproval(newDocVO, approverEmpNums);


    }

    // 내 참조함 조회(로그인 사용자 기준 조회)
    @Override
    @Transactional(readOnly = true)
    public List<ResponseApprovalDto> getReferenceBox(String empNum){
        String cleanEmpNum = empNum != null ? empNum.trim() : null;
        if(cleanEmpNum == null || cleanEmpNum.isBlank()){
            throw new IllegalArgumentException("사번 정보가 비어있습니다. ");
        }
        return approvalMapper.selectReferenceBox(cleanEmpNum);
    }


    // 문서 상세 조회(로그인 사용자 기준 조회 + 참조자 최초 읽음 처리)
    @Override
    @Transactional
    public ResponseApprovalDetailDto getApprovalDetail(Long docId, String viewerEmpNum){
        ResponseApprovalDetailDto detail = getApprovalDetail(docId);

        String cleanViewerEmpNum = viewerEmpNum != null ? viewerEmpNum.trim() : null;
        if(cleanViewerEmpNum != null && !cleanViewerEmpNum.isBlank()){
            approvalMapper.updateReferenceReadStatus(docId, cleanViewerEmpNum);

            // 읽음 처리 직후 최신 참조자 목록으로 갱신
            detail.setReferences(approvalMapper.selectReferencesByDocId(docId));

        }

        return detail;

    }
    
    // 상신 시 참조자 목록 등록
    @Override
    @Transactional
    public void registerReferences(Long docId, String addedByEmpNum, List<String> refEmpNums){
       if(docId == null){
        throw new IllegalArgumentException("문서 번호가 올바르지 않습니다.");
       }

       String cleanAddedBy = addedByEmpNum != null ? addedByEmpNum.trim() : null;
       if(cleanAddedBy == null || cleanAddedBy.isBlank()){
        throw new IllegalArgumentException("등록자 사번이 비었습니다.");
       }

       if(refEmpNums == null || refEmpNums.isEmpty()){
        return; 
       }

      

    // 요청목록 내 문서별 참조인 중복 제거 제약 조건 및 공백 정리
    List<String> cleanEmpNums = new ArrayList<String>();

    for (int i = 0; i< refEmpNums.size(); i++){
        String raw = refEmpNums.get(i);
        if(raw == null){
            continue;
        }

        String trimmed = raw.trim();
        if (trimmed.isEmpty()){
            continue;
        }

        if(!cleanEmpNums.contains(trimmed)){
            cleanEmpNums.add(trimmed);
        }

    }

     for(int i =0; i<cleanEmpNums.size(); i++){
        String cleanRefEmpNum = cleanEmpNums.get(i);
        approvalMapper.insertApprovalReference(docId, cleanRefEmpNum, "DRAFT", cleanAddedBy);
        

       }
  
       
    }

    // 전결 처리 (현재 차례 결재선 전결 + 문서 APPROVED/전결 플래그 종결)
    @Override
    @Transactional
    public void processProxyApproval(Long docId, String approverEmpNum, String proxyReason){

        // [1단계 검증: 문서 번호, 결재자 사번, 전결 사유 필수값 및 공백 정리]
        if(docId == null){
            throw new IllegalArgumentException("문서 번호가 올바르지 않습니다.");
        }

        String cleanEmpNum = approverEmpNum != null ? approverEmpNum.trim() : null;
        if(cleanEmpNum == null || cleanEmpNum.isBlank()){
            throw new IllegalArgumentException("결재자 사번이 비어 있습니다.");
        }

        String cleanReason = proxyReason != null ? proxyReason.trim() : null;
        if(cleanReason == null || cleanReason.isBlank()){
            throw new IllegalArgumentException("전결 사유를 입력해야 합니다.");
        }

        // [2단계 조회: 문서 상세 및 결재 진행 가능상태 확인]
        ResponseApprovalDetailDto detail = getApprovalDetail(docId);

        String docStatus = detail.getDocStatus();
        if ("APPROVED".equals(docStatus)) {
            throw new IllegalStateException("이미 승인된 문서입니다.");
        }
        if ("REJECTED".equals(docStatus)) {
            throw new IllegalStateException("이미 반려된 문서입니다.");
        }
        if ("WITHDRAWN".equals(docStatus)) {
            throw new IllegalStateException("회수된 문서입니다.");
        }
       
        if(!"PENDING".equals(detail.getDocStatus())){
            throw new IllegalStateException("이미 처리가 완료되었거나 진행 중이 아닌 문서입니다.");
        }

        List<ResponseApprovalDetailDto.ResponseAlDto> lines = detail.getApprovalLines();
        if(lines == null || lines.isEmpty()){
            throw new IllegalStateException("결재선 정보가 존재하지 않습니다.");
        }

        // [3단계 탐색 : 현재 대기(WAITING) 중인 첫 번째 결재선 찾기]
        ResponseApprovalDetailDto.ResponseAlDto currentLine = null;
        for(int i = 0; i< lines.size(); i++){
            ResponseApprovalDetailDto.ResponseAlDto line = lines.get(i);
            if("WAITING".equals(line.getLineStatus())){
                currentLine = line;
                break;
            }
        }

        // [4단계 권한 검증 : 대기 단계 존재 여부 및 본인 차례 일치 확인]
        if(currentLine == null){
            throw new IllegalStateException("대기 중인 결재 단계가 없습니다.");
        }
        if(!cleanEmpNum.equals(currentLine.getApproverEmpNum())){
            throw new IllegalStateException("현재 결재 차례가 아닙니다.");
        }


        // 결재선 전결 반영 (현재 코드 기준 comment/reason 두 인자에 cleanReason 전달)
        int lineUpdated = approvalMapper.updateApprovalLineProxy
        (currentLine.getLineId(), cleanReason, cleanReason);

        if(lineUpdated ==0){
            throw new IllegalStateException("결재선 전결 처리에 실패했습니다.");
        }

        // 문서 APPROVED 및 전결 플래그(1)로 종결
        int docUpdated = approvalMapper.updateApprovalDocProxyApproved(docId, "APPROVED", 1);
        if(docUpdated == 0){
            throw new IllegalStateException("문서 종결 처리에 실패했습니다.");

        }

        // 상신 확정 시 참조자 상태 전환 (DRAFT -> ACTIVE)
       
        approvalMapper.updateReferenceStatusByDocId(docId, "ACTIVE");


        
    }

    

 



}
