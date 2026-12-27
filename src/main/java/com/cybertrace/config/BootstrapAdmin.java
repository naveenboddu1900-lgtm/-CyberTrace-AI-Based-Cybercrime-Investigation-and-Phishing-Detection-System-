package com.cybertrace.config;
import com.cybertrace.model.AppUser; import com.cybertrace.repository.UserRepository;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class BootstrapAdmin {
 @Bean CommandLineRunner seedAdmin(UserRepository repo,PasswordEncoder encoder){return args->{
  if(!repo.existsByUsername("admin")){AppUser u=new AppUser();u.setUsername("admin");u.setEmail("admin@cybertrace.local");u.setPassword(encoder.encode("ChangeThisAdmin123!"));u.setRole("ADMIN");repo.save(u);}
 };}
}
