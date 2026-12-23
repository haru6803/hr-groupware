package com.practice.practice02.DTO;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class ResponseApprovalDetailDto {

    // approval_doc (문서 정보)
    private Long docId;
    private String drafterEmpNum;
    private String docType;
    private String title;
    private String Content;
    private String docStatus;
    private LocalDateTime createdAt;

    // 전결 종결 여부 (approval_doc.is_proxy_approved)
    private Integer isProxyApproved;


    // 기안자 정보 (users 조인)
    private String drafterName;
    private String drafterDept;
    private String drafterPosition;

    // 전체 결재선 목록
    private List<ResponseAlDto> approvalLines;


    // 참조자 목록 (approval_reference + employees 조인)
    private List<ResponseRefDto> references;


    @Data
    public static class ResponseAlDto{
        private Long lineId;
        private Long docId;
        private String approverEmpNum;
        private Integer stepOrder;
        private String lineStatus;
        private String comment;
        private LocalDateTime approvedAt;

        // 결재자 정보 (users 조인)
        private String approverName;
        private String approverDept;
        private String approverPosition;
    
        
    }


    // 참조자 응답용 중첩 DTO 
    @Data
    public static class ResponseRefDto{
        private Long refId;
        private Long docId;
        private String refEmpNum;
        private String refType;
        private Integer isRead;
        private LocalDateTime readAt;
        private String refName;
        private String refDept;
        private String refPosition;


    }


    
}
