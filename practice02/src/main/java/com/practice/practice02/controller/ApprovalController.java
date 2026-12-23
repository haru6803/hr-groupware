package com.practice.practice02.controller;

import java.security.Principal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.practice.practice02.DTO.ResponseApprovalDetailDto;
import com.practice.practice02.DTO.ResponseApprovalDto;
import com.practice.practice02.VO.ApprovalDocVO;
import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.service.ApprovalService;
import com.practice.practice02.service.UsersService;

import lombok.RequiredArgsConstructor;




@Controller
@RequiredArgsConstructor
public class ApprovalController {

    private final UsersService usersService;
    private final ApprovalService approvalService;

    //숫자가 작을수록 상위직책

    private static final Map<String, Integer> POSITION_ORDER = Map.ofEntries(
        Map.entry("대표이사", 1),
        Map.entry("사장",2),
        Map.entry("이사", 3),
        Map.entry("부장", 4),
        Map.entry("차장", 5),
        Map.entry("과장", 6),
        Map.entry("대리", 7),
        Map.entry("사원", 8)

    );

    // 여기는 조직도 전용 페이지(/org -> organization-diagram.html)

    @GetMapping("/org")
    public String organizationChart(Principal principal, Model model){
        if(principal != null){
            UsersVO loginUser = usersService.getUserByEmpNum(principal.getName());
            model.addAttribute("loginUser",loginUser);
        }

        List<UsersVO> allUsers = usersService.getAllUsers();

        // 직급 우선순위(위→아래) -> 이름순으로 정렬
        Comparator<UsersVO> hierarchyComparator = 
        Comparator.comparingInt((UsersVO u) -> getPositionRank(u.getPosition()))
        .thenComparing(u -> u.getUsername() != null ? u.getUsername() : "");

        List<UsersVO> sortedUsers = allUsers.stream()
            .sorted(hierarchyComparator)
            .collect(Collectors.toList());
        
            
        // 부서(dept)별로 묶기 (부서명 오름차순 유지)
        Map<String, List<UsersVO>> deptGroups = sortedUsers.stream()
            .collect(Collectors.groupingBy(u -> (u.getDept() != null && !u.getDept().isBlank())
            ? u.getDept() : "미지정 부서",
            LinkedHashMap::new,
            Collectors.toList() ));

        
        model.addAttribute("deptGroups", deptGroups);
        return "organization-diagram";
     }



     //전자결재 화면(approval.html)으로 연결하고 로그인 사원 부서를 기본값으로 전달
     @GetMapping("/approval")
     public String approvalPage(Principal principal, Model model){
        String defaultDept = "ALL"; // 비로그인 시 기본 부서 필터값

        if(principal != null){
            UsersVO loginUser = usersService.getUserByEmpNum(principal.getName());
            model.addAttribute("loginUser",loginUser);

            //로그인한 사원의 dept를 전자결재 화면 부서의 선택의 기본값으로 설정
            if(loginUser != null && loginUser.getDept() != null && !loginUser.getDept().isBlank()){
                defaultDept = loginUser.getDept();
            }

        }

        List<UsersVO> allUsers = usersService.getAllUsers();

        // 직급 우선순위 -> 이름순 정렬 (결재자 선택 목록용)
        Comparator<UsersVO> hierarchyComparator =
        Comparator.comparingInt((UsersVO u) -> getPositionRank(u.getPosition()))
        .thenComparing(u -> u.getUsername() != null ? u.getUsername() : "");

        List<UsersVO> sortedUsers = allUsers.stream()
            .sorted(hierarchyComparator)
            .collect(Collectors.toList());

        // 부서 목록 추출 (타 부서 상신 선택용)
        
        List<String> deptList = sortedUsers.stream()
            .map(u -> (u.getDept() != null && !u.getDept().isBlank()) ? u.getDept() : "미지정부서 ")
            .distinct()
            .collect(Collectors.toList());

        model.addAttribute("defaultDept", defaultDept); //기본 선택 부서 
        model.addAttribute("deptList", deptList);    // 선택 가능한 부서 목록
        model.addAttribute("candidateUsers", sortedUsers); //전체 사원 후보 목록
        return "approval";
    }



     private int getPositionRank(String position){
        if(position == null || position.isBlank()){
            return 999;
        }

        return  POSITION_ORDER.getOrDefault(position, 500);

     }


//전자결재 기안 상신 처리 (POST / approval)     
@PostMapping("/approval")
public String submitApproval(@ModelAttribute ApprovalDocVO docVO,
                             @RequestParam(name = "approverEmpNum", required = false)
                             //리스트로 받아 3명의 결재자가 순서대로 들어올 수 있게 한다.
                             List<String> approverEmpNum,

                             // 상신시 함께 전달되는 참조자 사번 목록
                             @RequestParam(name = "refEmpNums", required = false) List<String> refEmpNums,

                             Principal principal,
                             RedirectAttributes redirectAttributes){
                                
    //비로그인 상태면 로그인 페이지로 이동
    if(principal == null){
        return "redirect:/users/login";
    }
    
    // 로그인한 사원 사번(principal.getName()을 기안자 사번으로 세팅)
    docVO.setDrafterEmpNum(principal.getName());

    try{
        // Service에 기안 문서와 결재자 목록을 넘겨 상신 처리 후 생성된 docId 수신
        Long docId = approvalService.submitApproval(docVO, approverEmpNum);

        // 참조자 사번 목록이 넘어오면 상신 문서 기준 참조자 등록
        if(refEmpNums != null && !refEmpNums.isEmpty()){
            approvalService.registerReferences(docId, principal.getName(), refEmpNums);
        }


        redirectAttributes.addFlashAttribute("msg", "기안이 상신되었습니다. (문서번호: "+ docId +")");
    } catch (IllegalArgumentException | IllegalStateException e){
        //입력값 누락이나 처리 실패 시.. 안내메시지와 함께 화면 복귀
        redirectAttributes.addFlashAttribute("errorMsg",e.getMessage());
    }

    return "redirect:/approval";
}


//       ===== 내 결재함 & 내 기안함 ====

// 내 결재함(/approval/approval-box)

@GetMapping("/approval/approval-box")
public String approvalBoxPage(Principal principal, Model model) {
    if(principal == null){
        return "redirect:/users/login";
    }

    String loginEmpNum = principal.getName();
    UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);

    List<ResponseApprovalDto> approvalBoxList = 
    approvalService.getApprovalBox(loginEmpNum);

    model.addAttribute("loginUser",loginUser);
    model.addAttribute("approvalBoxList", approvalBoxList);

    return "approval-box";

}

// 내 기안함(/approval/draft-box)

@GetMapping("/approval/draft-box")
public String draftBoxPage(Principal principal, Model model) {
    
    if(principal == null){
        return "redirect:/users/login";
    }

    String loginEmpNum = principal.getName();
    UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);

    List<ResponseApprovalDto> draftBoxList = 
    approvalService.getDraftBox(loginEmpNum);

    model.addAttribute("loginUser", loginUser);
    model.addAttribute("draftBoxList",draftBoxList);

    return "draft-box";

    
    }


// 내 참조함(/approval/reference-box)
@GetMapping("/approval/reference-box")
public String referenceBoxPage(Principal principal, Model model) {
    if(principal == null){
        return "redirect:/users/login";
    }

    String loginEmpNum = principal.getName();
    UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);

    List<ResponseApprovalDto> referenceBoxList =
    approvalService.getReferenceBox(loginEmpNum);

    model.addAttribute("loginUser", loginUser);
    model.addAttribute("referenceBoxList", referenceBoxList);

    return "reference-box";


}



// 전자결재 문서 상세 조회 (/approval/detail?docId=1)
// from 파라미터 : 기본값 없음, draft-box에서 진입 시 'draft' 전달

@GetMapping("/approval/detail")
public String approvalDetailPage(@RequestParam ("docId") Long docId,
                                 @RequestParam(value = "from", required = false) String from,
                                  Principal principal,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
    if(principal == null){
        return "redirect:/users/login";
    }

    String loginEmpNum = principal.getName();
    UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);

    try{
        ResponseApprovalDetailDto detail = approvalService.getApprovalDetail(docId, loginEmpNum);
        model.addAttribute("loginUser",loginUser);
        model.addAttribute("detail",detail);

        //화면 타이틀 분기용
        model.addAttribute("fromBox", from);
        return "approval-detail";
    }catch(IllegalArgumentException e){
        redirectAttributes.addFlashAttribute("errorMsg",e.getMessage());
        return "redirect:/approval/approval-box";
    }

}

// 전자결재 승인 / 반려 처리 (POST /approval/process)

@PostMapping("/approval/process")
public String processApproval(@RequestParam("docId") Long docId,
                              @RequestParam("action") String action,
                              @RequestParam(value = "comment", required = false) String comment,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

// 비로그인 상태시 로그인 페이지로 이동
if(principal == null){
    return "redirect:/users/login";
}

// 현재 로그인한 사용자 사번(empNum) 확보
String approverEmpNum = principal.getName();

try{

    // 서비스 계층으로 승인/반려 비지니스 로직 위임
    approvalService.processApproval(docId, approverEmpNum, action, comment);

    // 처리 구분(승인/반려)에 따라 사용자 안내 메시지 분기
    String cleanAction = action != null ? action.trim().toUpperCase() : "";
    if("APPROVED".equals(cleanAction)){
        redirectAttributes.addFlashAttribute("msg", "승인 처리가 완료되었습니다.");
    }else{
        redirectAttributes.addFlashAttribute("msg", "반려 처리가 완료되었습니다.");
    }
    
}catch(IllegalArgumentException | IllegalStateException e){
    // 입력값 오류, 결재 차례 불일치, 상태 변경 실패 등 서비스 예외 메시지 전달
    redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
}

// 처리 후 해당 문서의 상세 화면으로 리다이렉트

return  "redirect:/approval/detail?docId=" + docId;

  
}


// [전결 처리]
@PostMapping("/approval/{docId}/proxy")
public String processProxyApproval(@PathVariable("docId") Long docId,
                                   @RequestParam("proxyReason") String proxyReason,
                                   Principal principal,
                                   RedirectAttributes redirectAttributes) {
    if(principal == null){
         return "redirect:/users/login";
    }

    String approverEmpNum = principal.getName();

    try{
        approvalService.processProxyApproval(docId, approverEmpNum, proxyReason);
        redirectAttributes.addFlashAttribute("msg","전결 처리가 완료되었습니다.");

    }catch(IllegalArgumentException | IllegalStateException e){
        redirectAttributes.addFlashAttribute("errorMsg",e.getMessage());
    }
    
    return "redirect:/approval/detail?docId=" + docId; 
    
   
}
 

// 문서별 참조자 등록
@PostMapping("/approval/{docId}/references")
public String registerReferences(@PathVariable("docId") Long docId,
                                 @RequestParam(name = "refEmpNums", required = false) List<String> refEmpNums,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
    
    if(principal == null){
        return "redirect:/users/login";
    }

    String addedByEmpNum = principal.getName();

    try{
        approvalService.registerReferences(docId, addedByEmpNum, refEmpNums);
        redirectAttributes.addFlashAttribute("msg","참조자 등록이 완료되었습니다.");
    }catch(IllegalArgumentException | IllegalStateException e){
        redirectAttributes.addFlashAttribute("errorMsg",e.getMessage());
    }
    
    return "redirect:/approval/detail?docId=" + docId;
}






// [회수 기능] 기안자가 PENDING 또는 REJECTED 문서를 WITHDRAWN으로 회수

@PostMapping("/approval/{docId}/withdraw")
public String withdrawApproval(@PathVariable("docId") Long docId,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
    
    if(principal == null){
        return "redirect:/users/login";
    }

    // 로그인 사용자 사번 확보
    String drafterEmpNum = principal.getName();
    
    try{
        // 서비스 회수 로직 호출
        approvalService.withdrawApproval(docId, drafterEmpNum);
        redirectAttributes.addFlashAttribute("msg","문서가 회수되었습니다.");
    }catch (IllegalArgumentException | IllegalStateException e){

        // 검증,권한,상태 등 예외메시지 전달
        redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());

    }

    return "redirect:/approval/detail?docId=" + docId; 

}

// [재기안 기능] 기안자가 REJECTED 또는 WITHDRAWN 문서를 바탕으로 새 기안 상신

@PostMapping("/approval/{sourceDocId}/resubmit")
public String resubmitApproval(@PathVariable("sourceDocId") Long sourceDocId,
                               @ModelAttribute ApprovalDocVO newDocVO,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
    if (principal == null){
        return "redirect:/users/login";
    }
    
    String drafterEmpNum = principal.getName();

    try{
        Long newDocId = approvalService.resubmitApproval(sourceDocId, drafterEmpNum, newDocVO);
        redirectAttributes.addFlashAttribute("msg","재기안이 상신되었습니다. (새 문서번호: " + newDocId + ")");
        return "redirect:/approval/detail?docId=" + newDocId;
    }catch(IllegalArgumentException | IllegalStateException e){
        redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        return "redirect:/approval/detail?docId=" + sourceDocId;
    }
    
    
}




    

}