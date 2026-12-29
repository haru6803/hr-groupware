package com.practice.practice02.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component  //스프링이 자동으로 객체를 만들어 줌. 컴포넌트 어노테이션은 기본 싱글톤
public class FileUtils {

    // 기본 업로드 경로 (Render/로컬 환경변수 우선, 미설정 시 OS별 기본 경로 사용)
    private static final String BASE_UPLOAD_DIR = resolveBaseUploadDir();

    private static String resolveBaseUploadDir() {
        String envUploadDir = System.getenv("UPLOAD_BASE_DIR");
        if (envUploadDir != null && !envUploadDir.isBlank()) {
            return envUploadDir;
        }
        String osName = System.getProperty("os.name", "").toLowerCase();
        return osName.contains("win") ? "D:/practice02/uploads-test" : "/tmp/upload";
    }

    //허용할 확장자(소문자)
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
        "jpg","jpeg","png","gif","pdf","docx","txt"
        
    );

    //최대 파일 크기 (10MB)
    private static final long MAX_FILE_SIZE = 10*1024*1024;

    //파일저장
    @SuppressWarnings("null")
    public String saveFile(MultipartFile file){
        validateFile(file);
        
        try{
            // 업로드 경로 생성
            // 2줄은 자바에서 하드디스크에 접속하기 위한 자원 획득
            Path uploadPath = Paths.get(BASE_UPLOAD_DIR);
            // C:/upload 디렉토리가 없으면 생성해라.. 
            Files.createDirectories(uploadPath);

            //확장자 및 파일명 생성
            String ext = getExtension(file.getOriginalFilename()); 

            //파일이 업로드 된 시점의 시간을 문자열 타입으로 생성
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss")
            .format(new Date());

            //무작위로 문자열 생성
            String uuid = UUID.randomUUID().toString();

            //timestamp + "_" + uuid + "." + ext 조합으로 새로운 fileName 문자열을 만든다.
            //이유는 클라이언트가 올린 파일명은 중복 될 수 있으니 c:upload에 저장할 때는
            //중복되지 않는 새 이름으로 저장하려고

            String fileName = timestamp + "_" + uuid + "." + ext;

            // 경로와 새로 만든 파일명을 조합해 전체 경로를 만든다.
            Path fullPath = uploadPath.resolve(fileName);

            //전체 경로에 파일 저장
            file.transferTo(fullPath.toFile());

            //전체 경로 리턴
            return fullPath.toString().replace("\\", "/");

        }catch (IOException e){
            throw new RuntimeException("파일저장 실패: "+ e.getMessage(), e);
        }

        
    }

    // 파일 유효성 검사(확장자, 크기)

    private void validateFile(MultipartFile file){
        if(file == null || file.isEmpty()){
            throw new IllegalArgumentException("빈 파일입니다.");
        }

        String ext = getExtension(file.getOriginalFilename());
        if(!ALLOWED_EXTENSIONS.contains(ext.toLowerCase())){
            throw new IllegalArgumentException("허용되지 않은 파일 형식입니다." + ext);
        }

        if (file.getSize() > MAX_FILE_SIZE){
            throw new IllegalArgumentException("파일 크기가 10MB를 초과했습니다.");
        }

    }

    /**
     * 파일 삭제
     * 
     * @param filePath 삭제할 파일의 전체 경로
     * @return 삭제 성공 시 true, 파일이 없거나 실패 시 false
     */
    
    public boolean deleteFile(String filePath){
        if(filePath == null || filePath.trim().isEmpty()){
            return false;
        }

        try{
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        }catch (IOException e){
            System.err.println("파일 삭제 실패: " + e.getMessage());
            return false;

        }

    }

    
    // 파일 확장자 추출

    public String getExtension(String originalName){
        if(originalName == null) return "";
        int idx = originalName.lastIndexOf("."); 
        //마지막 .(dot)을 찾겠다.
        //예를 들어 abcd.jpg의 idx 값은 4이다.
        return (idx > 0) ? originalName.substring(idx+1).toLowerCase() : "";
        //예를 들어 abcd.jpg에서 abcd. (5) 다음부터 잘라내고 소문자로 입힌다. 

    }





    
}
