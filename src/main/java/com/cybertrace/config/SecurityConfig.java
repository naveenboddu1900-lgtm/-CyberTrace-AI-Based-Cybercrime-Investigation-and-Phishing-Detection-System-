package com.cybertrace.config;
import com.cybertrace.service.CustomUserDetailsService;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain filterChain(HttpSecurity http, CustomUserDetailsService uds)throws Exception{
  http.userDetailsService(uds).authorizeHttpRequests(a->a
   .requestMatchers("/register","/login","/css/**","/error").permitAll()
   .requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated())
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout").permitAll())
   .sessionManagement(s->s.maximumSessions(1));
  return http.build();
 }
}
