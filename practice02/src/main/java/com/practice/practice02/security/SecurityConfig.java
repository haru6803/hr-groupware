package com.practice.practice02.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.practice.practice02.repository.BoardRepository;
import com.practice.practice02.repository.UsersRepository;

@Configuration //컨테이너(스프링이 Bean을 관리) 매칭. 이 클래스는 스프링이
               //객체(Bean)를 관리하도록 해줘
public class SecurityConfig {

    //다음 함수로 객체(Bean)를 만들어 줘. 리턴을 보니 BCryptPasswordEncoder()가 생성자네
    //흐름 : BCryptPasswordEncoder()  생성자로 객체(Bean)를 만들어 달라는 코드
    //BCryptPasswordEncoder > 클래스 > 역할과 기능...
    //BCryptPasswordEncoder 역할은 평문을 암호화시키는 역할..
    // 실무는 평문으로 비밀번호를 저장하지 않고. 시큐리티에서는 비밀번호를 암호화 해서 저장하도록

    private final BoardRepository boardRepository;
    private final UsersRepository usersRepository;



    SecurityConfig(UsersRepository usersRepository, BoardRepository boardRepository) {
        this.usersRepository = usersRepository;
        this.boardRepository = boardRepository;
    }



    @Bean 
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();  //생성자.. 클래스 이름.. 클래스는 추상화.. 어떤 역할
    }



    //스프링은 요청이 들어오면 필터(SecurityFilterChain) > 인터셉터 > 컨트롤러 순으로 진입
    //경찰청에 가려면 먼저 게이트를 통과 하고.. 인포를 통과하고 면허증 갱신 컨트롤러 진입
    //게이트가 필터 같은 느낌
    //인증인가를 컨트롤러 진입하기 전에 필터에서 처리하기 위해 필터를 하나 만들겠다.

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
       //HttpSecurity는 시큐리티에서 필터에 들어가는 내용
       http
       .csrf(csrf -> csrf.disable()) //csrf 기능 끔
       .authorizeHttpRequests(auth -> auth
            .requestMatchers("/","/css/**","/js/**",
                "/img/**",
                "/users/join",
                "/users/login"
            ).permitAll() //누구나 접근 가능

            .anyRequest().authenticated() //나머지는 인증만 필요
       )
       //로그인에 대한 과정에 대한 설정.. 프레임워크 설정하면 프레임워크가 알아서 처리
       //단점 : 프레임의 동작을 이해하는게.. 원리적인 이론이 아닌 시스템이해..
       .formLogin(login -> login
            //requestMatchers 인증받으라고 하면 이리로 가라고 컨트롤러 지정

            .usernameParameter("empNum")

            .loginPage("/users/login")
            //클라이언트가 로그인을 요청하면 loginProcessingUrl을 잡아버린다 <중요>
            //   "/login" 적혀 있다는 것은 클라이언트가 요청할 때 /login이라고 요청. method : post
            //즉 클라이언트가 post 방식으로  /login을 요청하면 loginProcessingUrl 이놈이 잡아서
            //인증절차를 진행함. 만약 클라이언트가 users/login이라고 하면
            //loginProcessingUrl 잡지 않습니다. 이유는 설정값은 /login이라서.. 달라서..
            .loginProcessingUrl("/login")

            
            .defaultSuccessUrl("/",true)
            //loginProcessingUrl 로그인이 성공하면 .. 컨트롤러 /  이동해라

            .failureUrl("/users/login?error")
            //loginProcessingUrl 로그인이 실패한다면 /users/login 이동하면서 error표시추가
            .permitAll()

            // 내용추가
            // loginProcessingUrl 잡았다면 인증해야 한다
            // 인증은 클라이언트가 보낸 empNum, password로 데이터 베이스에서 조회를 한 후..
            // 인증 최종 판단이 나온다.
            // 그러면 이건 누가하나? UsersDatailsService를 구현받은 클래스의
            // loadUserByUsername이라는 메서드가 수행.
            // 그래서 우린 이걸 만들어야 함.

        )
        .logout(logout -> logout
            //클라이언트가 로그아웃을 요청하면 스프링 시큐리티가 자동으로 로그아웃 시켜 줌
            .logoutUrl("/logout")
            .logoutSuccessUrl("/users/login?logout")
            .permitAll()

         );

         return http.build(); //build는 객체 만들다.. 
    
     }

    /*@Bean
    CommandLineRunner encodeExistingPasswords(UsersRepository usersRepository,
    PasswordEncoder passwordEncoder){
        return args ->{
            for(UsersVO user : usersRepository.selectAllUsers()){
                String pw = user.getPassword();
                if(pw != null && !pw.startsWith("$2")){
                    String encoded = passwordEncoder.encode(pw);
                    usersRepository.updatePassword(user.getEmpNum(), encoded);
                }
        
            }
            System.out.println("기존 비밀번호 BCrypt 변환 완료");
        };

    }      */

}
       
    
