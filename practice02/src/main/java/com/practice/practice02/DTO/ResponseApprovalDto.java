package com.practice.practice02.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ResponseApprovalDto {

    // approval_doc (문서 정보)
    
    private Long docId;                 //ad.doc_id
    private String docType;             //ad.doc_type
    private String title;               //ad.title
    private String docStatus;           //ad.doc_status
    private LocalDateTime createdAt;    //ad.created_at
    private String drafterEmpNum;       //ad.drafter_emp_num
    private Integer isProxyApproved;    //ad.is_proxy_approved (전결 여부)

    // employees (기안자 정보 - AS 별칭과 이름 일치할 것)

    private String drafterName;         //e.name AS drafterName
    private String drafterDept;         //e.dept AS drafterDept
    private String drafterPosition;     //e.position AS drafterPosition
    
    
    // approval_line (결재선 정보)

    private Long lineId;                //al.line_id
    private Integer stepOrder;          //al.step_order
    private String approverEmpNum;      //al.approver_emp_num (기안함 쿼리 포함)
    private String lineStatus;          //al.line_status
    private String comment;             //al.comment
    private LocalDateTime approvedAt;   //al.approved_at


    // approval_reference (참조함 목록 조회용)
    
    private Integer refIsRead;
    private LocalDateTime refReadAt;




}
