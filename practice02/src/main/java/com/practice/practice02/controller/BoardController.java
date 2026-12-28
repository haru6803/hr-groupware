package com.practice.practice02.controller;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
//로그인 사용자 사번(Principal) 및 회원 정보 조회(UsersService, UsersVO)를 위한 import
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
//수정&삭제 시 작성자 본인 및 관리자(ROLE_ADMIN) 권한 검증을 위한 import
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.practice.practice02.DTO.RequestBoardDto;
import com.practice.practice02.DTO.ResponseBoardDto;
import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.service.BoardService;
import com.practice.practice02.service.UsersService;

import lombok.RequiredArgsConstructor;





@Controller
@RequestMapping("/board")
@RequiredArgsConstructor   //멤버변수에서 final로 작성된 변수는 컨테이너로 부터 주소를 주입시켜 줌  
public class BoardController {

    // BoardService 인터페이스에 의존
    // 객체를 만들지 않고 @RequiredArgsConstructor 이 어노테이션이 있어서
    // 컨테이너로부터 주소를 주입 받음.
    // 단, 조건은 컨테이너에 BoardService 타입의 객체가 이미 만들어져 있어야 함.
    // 그래서 BoardService 구현체의 클래스 이름 위에 @Service를 붙임.

    

    private final BoardService boardService;

    // 로그인한 사용자의 이름(username)과 직급(position)을 조회하기 위한 UsersService 주입
    private final UsersService usersService;
   
    @Value("${upload.base-dir}")
    private String uploadBaseDir;


    


    @GetMapping("")
    public String boardList(
        @RequestParam(name="page", defaultValue="1") int page, Model model) {
            //클라이언트로 부터 name="page" page라는 파라미터를 받는데.. 없다면 기본값 1이다.
            
            // select * from board; 글의 결과 값을  view넘겨

            // 페이징이 있을 때 offset과, size를 넘겨줘야 한다
            // 작업시 현재 페이지 정보는 클라이언트가 줘야 합니다.
            int size = 10; // 페이지당 게시물 수
            int totalsize = boardService.getTotal(); // 전체 게시물 수

            List<ResponseBoardDto> boardList = boardService.getBoardList(); // DB에서 조회한 전체 게시글 목록을 담는 리스트 변수
            model.addAttribute("boardList", boardList); // Thymeleaf(bbs.html)에서 ${boardList}로 접근할 수 있도록 모델에 추가
            model.addAttribute("totalsize", totalsize); // 전체 게시물 수를 뷰에 전달하기 위한 모델 속성
            model.addAttribute("page", page); // 현재 페이지 번호를 뷰에 전달하기 위한 모델 속성
            model.addAttribute("size", size); // 페이지당 게시물 수를 뷰에 전달하기 위한 모델 속성

            return "board/bbs";
    }

    // 글쓰기 폼
    @GetMapping("/write")
    public String boardWrite(Model model) {
        model.addAttribute("boardList",boardService.getBoardList());
        return "board/bbs";
    }
    
    // /board/write와 /board/process 중복 방지를 위해 
    // 기존 @PostMapping("/write") 핸들러 주석 처리
    // (첨부파일 포함 저장인 /board/process로 일원화)
    // 글쓰기 폼 제출(/board/write, POST)을 받아 DB에 저장하고 목록으로 리다이렉트
    // 로그인 된 계정의 empNum과 (username + position)으로 작성자 정보를 고정하도록
    // Principal 파라미터 추가
    
    /* 
    @PostMapping("/write")
    public String writeBoard(@ModelAttribute RequestBoardDto bdto, Principal principal) { 
        // 폼 입력값(typeName, userName, pass, title, content)이 세터를 통해 자동으로 담긴 DTO 객체

        // 인증 객체에서 로그인한 사번(empNum) 추출 및 DB 회원 정보 조회
        String loginEmpNum = principal.getName();
        UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);

        //사번 고정 및 작성자명(username + " " + position) 조합 고정
        bdto.setEmpNum(loginEmpNum);
        if(loginUser != null){
            String name = loginUser.getUsername() != null ? 
            loginUser.getUsername().trim() : "";
            String position = loginUser.getPosition() != null ? 
            loginUser.getPosition().trim() : "";
            String formattedWriter = position.isEmpty() ? name : (name + " " + position).trim();
            bdto.setUserName(formattedWriter); 
        }


        boardService.createBoard(bdto);
        return "redirect:/board"; // 저장 직후 목록(/board)을 다시 요청해 새 글이 바로 보이도록 이동
    }

    */

    @GetMapping("/detail")
    public String boardDetail(@RequestParam("id") int id, Model model) {
        // 게시글 고유 번호(id)로 단건 조회 및 첨부파일 목록 함께 조회
        ResponseBoardDto post = boardService.getBoardById(id); 
        model.addAttribute("post", post);
        return "board/detail";
    }

    // 작성자 본인(empNum) 또는 관리자(ROLE_ADMIN) 여부를 판별해주는 헬퍼 메서드

    private boolean canModifyOrDelete(ResponseBoardDto targetPost, Authentication auth){
      if(targetPost == null || auth == null || !auth.isAuthenticated()){
        return false;
      }
      String loginEmpNum = auth.getName();
      boolean isOwner = targetPost.getEmpNum() != null 
      && targetPost.getEmpNum().equals(loginEmpNum);
      
      boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> "ROLE_ADMIN".equals
                        (grantedAuthority.getAuthority()));

      return isOwner || isAdmin;

    }
      
     // 게시글 수정 처리 (/board/update, POST) - 작성자 본인 또는 관리자만 허용
     @PostMapping("/update")
     public String updateBoard(@ModelAttribute RequestBoardDto bdto, Authentication auth){
        ResponseBoardDto targetPost = boardService.getBoardById(bdto.getId());
        if(!canModifyOrDelete(targetPost, auth)){
            return "redirect:/board";
        }
        boardService.updateBoard(bdto);
        return "redirect:/board/detail?id="+targetPost.getId();
     }
     
     //게시글 삭제 처리 (/board/delete, POST) - 작성자 본인 또는 관리자만 허용
     @PostMapping("/delete")
     public String deleteBoard(@RequestParam("id") int id, Authentication auth){
        ResponseBoardDto targetPost = boardService.getBoardById(id);
        if(!canModifyOrDelete(targetPost, auth)){
            return "redirect:/board";
        }
        boardService.deleteBoard(id);
        return "redirect:/board";
     


    }

    // *수정* saveBoard에 Principal 파라미터 추가하여 
    // 로그인 사번 및 작성자명(username + position) 고정 처리 및 title 널 안전 체크 반영
    @PostMapping("/process")
    public String saveBoard(@ModelAttribute RequestBoardDto bdto,
                            @RequestParam(value = "files", required = false)
                            List<MultipartFile> files,
                            Principal principal //로그인 사용자 사번 조회용 Principal 주입
    ) {
        // title이 null일 때 NullPointerException 방지를 위해 null 및 공백 체크
        if(bdto.getTitle() == null || bdto.getTitle().trim().isEmpty()){
            return "/error";
        } else{
            //*수정 */
            //로그인 사용자 사번(empNum) 추출 및 DB 회원 정보 기반 작성자명 고정
            if(principal != null){
                String loginEmpNum = principal.getName();
                UsersVO loginUser = usersService.getUserByEmpNum(loginEmpNum);
                bdto.setEmpNum(loginEmpNum);
                if(loginUser != null){
                    String name = loginUser.getUsername() != null ?
                    loginUser.getUsername().trim() : "";
                    String position = loginUser.getPosition() != null ?
                    loginUser.getPosition().trim() : "";
                    String formattedWriter = position.isEmpty() ? name : (name + " " + position).trim();
                    bdto.setUserName(formattedWriter);
                }
            }
            boardService.createBoard(bdto, files);
            return "redirect:/board";
        }
        
        
    }
    

    //위 코드는 응답 타입이 html. 즉 문자.
    //그런데 파일 다운로드는 바이너리 파일이다. 그래서 사용하는 객체가 많이 다르다.
    @GetMapping("/file/download")
    public ResponseEntity<Resource> downloadFile( //ResponseEntity라는 상자 안에 상자안 파일 데이터를 의미하는 Resource를 넣는다. 
        
        //요청 쿼리의 savedName 값을 서버 저장 파일명으로 전달받는다.
        @RequestParam("savedName") String savedName, //savedName은 서버에 저장될 파일명 (내부인식용)

        //요청 쿼리의 originalName 값을 다운로드 파일명으로 전달받는다.
        @RequestParam("originalName") String originalName)  // originalName은 외부 반출용 파일명

        throws Exception {  //다음 메서드 실행중 예외 발생시 500번에러로 넘기는 등 얘를 호출한 스프링MVC에게 던지겠다.

        
        // [수정] 설정값(uploadBaseDir) 기반 경로 조합 및 상위 경로 탈출(../) 방어
        Path baseDir = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path filePath = baseDir.resolve(savedName).normalize();
        if(!filePath.startsWith(baseDir)){
            return ResponseEntity.badRequest().build();
        }
        
        File file = filePath.toFile();
        if(!file.exists()){
            return ResponseEntity.notFound().build();
        }
        
        
        // Resource 생성
        Resource resource = new FileSystemResource(file); //FileSystemResource은 유통의 의미.. 
                                                          // file을 Resource타입으로 감싼다.(소포를 보낼땐 상자에 보내야 하니)

        /*
        * [파일명 인코딩 처리]
        *   - URLEncoder (java.net.URLEncoder):
        *     한글 및 특수문자가 포함된 파일명이 HTTP 헤더 전송시 깨지지 않게 퍼센트 인코딩을
        *     수행하는 유틸리티 객체. 
        * 
        *   - StandardCharsets (java.nio.charset.StandardCharsets):
        *     UTF-8 등 표준 문자 인코딩 규격을 오타 없이 상수로 제공하는 표준 객체.
        * 
        *   - replaceAll("\\+", "%20"):
        *     URLEncoder는 공백을 '+'로 변환하므로, HTTP 파일 다운로드 표준 규격에 맞추기 위해
        *     공백 퍼센트 코드인 '%20'으로 치환. 
        */

         String encodedFileName = URLEncoder.encode   //운반 전.. 박스를 소포의 성격을 갖게 만든다
                                                      //originalName을 URLEncoder에 접근에 인코드 시킨다. 
         (originalName, StandardCharsets.UTF_8) //StandardCharsets.UTF_8라는 URLEncoder의 기능으로 한글, 특수문자 깨지지 않게 한다.
         .replaceAll("\\+","%20"); //공백 보정
         
         
        /*
         [파일 다운로드용 ResponseEntity 구성(객체 및 빌더 메서드)]

         1. ResponseEntity.ok():
            - HTTP 상태 코드 200(OK)를 설정하며 응답 헤더와 본문을 구성할 수 있는 
              BodyBuilder 객체를 반환

         2. MediaType.APPLICATION_OCTET_STREAM (org.springframework.http.MediaType):
            - MIME 타입을 표현하는 객체로, 'application/octet-stream'은
              임의의 이진 데이터(바이너리 파일)를 의미하며 브라우저가 화면 표시 대신 파일 다운로드를
              처리하도록 유도함.
          
         3. HttpHeaders.CONTENT_DISPOSITION (org.springframework.http.HttpHeaders):
            - 표준 HTTP 헤더명 상수를 모아둔 객체로, 'Content-Disposition' 헤더에 'attachment'
              filename="..." 속성을 주어 브라우저에 해당 파일명으로 다운로드 창을 띄우도록 지시     

         4.  .body(resource):
            - 응답 본문(Payload)에 Resource(FileSystemResource 파일 스트림) 객체를 바인딩
              하고 최종 완성된 ResponseEntity<Resource> 객체를 생성해 반환합니다.     
        */
       return ResponseEntity.ok() //소포를 클라이언트에게 보낸다.
                .contentType(MediaType.APPLICATION_OCTET_STREAM)  // 화면에 띄울 때 html 문서형식이 아니라 다운로드 쪽으로 처리
                                                                  // 여기선 데이터가 바이너리 타입임을 브라우저에게 인식시킴
                .header(HttpHeaders.CONTENT_DISPOSITION,          //응답헤더 Content-Disposition 에게 
                "attachment;filename=\""+ encodedFileName + "\"") //렌더링이 아닌 첨부파일임을 인식시킴. 
                                                                  //내려받을 파일이름 
                                                      
                .body(resource);

                }
    
}
    


