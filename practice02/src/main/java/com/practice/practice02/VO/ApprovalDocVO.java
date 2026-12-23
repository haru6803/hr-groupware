package com.practice.practice02.VO;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * approval_doc 테이블 컬럼과 매핑되는 값 객체(VO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalDocVO {
    private Long docId;             // doc_id (PK, AUTO_INCREMENT)
    private String drafterEmpNum;   // drafter_emp_num (기안자 사번)
    private String docType;         // doc_type (문서 구분)
    private String title;           // title (제목)
    private String content;         // content (내용)
    private String docStatus;       // doc_status (기본값: PENDING)
    private LocalDateTime createdAt;// created_at (기본값: current_timestamp())

    // USERS 조인용
    private String drafterName;    //u.username
    private String drafterDept;    //u.dept  
    private String drafterPosition;  //u.position

    private int stepOrder; //al.step_order
    private String lineStatus; //al.line_status


    // 전결 및 참조함 조회용 필드
    private Integer isProxyApproved; // approval_doc.is_proxy_approved
    private Integer refIsRead; // approval_reference.is_read (참조함 목록용)
    private LocalDateTime refReadAt; // approval_reference.read_at (참조함 목록용)



}