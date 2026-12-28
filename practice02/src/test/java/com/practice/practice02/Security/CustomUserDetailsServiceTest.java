package com.practice.practice02.Security;

// 여기는 직원 정보 및 권한 검증 테스트

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.practice.practice02.VO.UsersVO;
import com.practice.practice02.repository.UsersRepository;
import com.practice.practice02.security.CustomUserDetailsService;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
    
    @Mock
    private UsersRepository usersRepository; // 실제 DB 대신 쓸 가짜 Repository

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService; // Mock을 주입받는 테스트 대상
    
    @Test
    @DisplayName("존재하는 사번(empNum)이면 UserDetails와 권한을 정상 반환")
    void loadUserByUsername_success(){

        // given : 테스트 재료 준비

        String empNum = "B00001";
        UsersVO usersVO = new UsersVO();
        usersVO.setEmpNum(empNum);
        usersVO.setPassword("$2a$10$encodedDummyPassword");
        usersVO.setRole("ADMIN");

        when(usersRepository.findByEmpNum(empNum)).thenReturn(usersVO);

        //when
        UserDetails result = customUserDetailsService.loadUserByUsername(empNum);

        //then
        assertNotNull(result);
        assertEquals(empNum, result.getUsername());
        assertEquals("$2a$10$encodedDummyPassword", result.getPassword());

        boolean hasAdminRole = false;
        for(GrantedAuthority authority : result.getAuthorities()){
            if("ROLE_ADMIN".equals(authority.getAuthority())){
                hasAdminRole = true;
            }
        }

        
        assertTrue(hasAdminRole);

        //0번 조회 및 중복조회 여부 확인
        verify(usersRepository, times(1)).findByEmpNum(empNum);


          // 여기 까지는 테스트용 UsersVO에 있는 필드들(empNum, password, role) 기준으로 
          // UserDetails 객체로 유실·변형 없이 매핑되었는지 검증
          // 그리고 empNum 기준 조회 결과를 통해 권한이 포함되어 있는지 확인
    }

    @Test
    @DisplayName("role이 null이면 기본 권한 ROLE_USER를 부여한다")
    void loadUserByUsername_defaultRoleUser(){
        
        //given
        String empNum = "B00001";
        UsersVO usersVO = new UsersVO();
        usersVO.setEmpNum(empNum);
        usersVO.setPassword("$2a$10$encodedDummyPassword");
        usersVO.setRole(null);


        //Mockito 가짜(@Mock) usersRepository에게 "누군가 findByEmpNum("B00001")을 부르면
        //DB에 가지 말고 위에서 만든 usersVO를 돌려줘"
        when(usersRepository.findByEmpNum(empNum)). thenReturn(usersVO);

        
        //when

        //@InjectMocks로 가짜 usersRepository가 끼워진 customUserDetailsService의 실제 메서드를 호출
        //usersRepository.findByEmpNum("B00001") → 가짜 usersVO 수신 → UserDetails 조립 → result
        UserDetails result = customUserDetailsService.loadUserByUsername(empNum);


        //then
        boolean hasUserRole = false;
        for(GrantedAuthority authority : result.getAuthorities()){
            if("ROLE_USER".equals(authority.getAuthority())){
                hasUserRole = true;
            }
        }
        assertTrue(hasUserRole);

    }

    @Test
    @DisplayName("존재하지 않는 사번이면 UsernameNotFoundException이 발생")
    void loadUserByUsername_notFound(){
        
        //given
        String empNum = "NO_SUCH_EMP";

        //Mockito 가짜(@Mock) usersRepository에게 "누군가 findByEmpNum("NO_SUCH_EMP")을 부르면
        //DB에 가지 말고 null을 돌려줘"
        when(usersRepository.findByEmpNum(empNum)).thenReturn(null);

        //when & then
        //보통 테스트는 반환값(UserDetails)을 변수에 담아 검사하지만, 
        //여기서는 예외가 터지는 것 자체가 결과라서 assertThrows(...)로 감싼다.
        UsernameNotFoundException exception = assertThrows(

            //UsernameNotFoundException 타입의 예외가 아니거나 예외가 없으면 테스트 실패

            UsernameNotFoundException.class,
            
                
                
                () -> customUserDetailsService.loadUserByUsername(empNum)
                //테스트할 메서드 호출시 람다 이용
                //new Executable()가 원형이지만 아직 이 내부 원리는 익히지 않는다.
                
            
        );

        assertEquals("존재하지 않는 사용자" + empNum, exception.getMessage());
        // assertThrows에서 걸러낸 예외와 예외가 아닌 것을 바탕으로]
        // 여기서는 예외 발생 시 예외 메세지만 비교(본체 파일과 테스트 파일간 일치 여부)

        verify(usersRepository, times(1)).findByEmpNum(empNum);

    }

}
