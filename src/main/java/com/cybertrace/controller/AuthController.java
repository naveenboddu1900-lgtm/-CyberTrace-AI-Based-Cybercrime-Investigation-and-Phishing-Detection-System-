package com.cybertrace.controller;
import com.cybertrace.model.AppUser; import com.cybertrace.repository.UserRepository; import com.cybertrace.service.AuditService;
import jakarta.validation.constraints.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
@Controller public class AuthController {
 private final UserRepository users;private final PasswordEncoder encoder;private final AuditService audit;
 public AuthController(UserRepository u,PasswordEncoder e,AuditService a){users=u;encoder=e;audit=a;}
 @GetMapping("/login")String login(){return "login";}
 @GetMapping("/register")String register(){return "register";}
 @PostMapping("/register")String doRegister(@RequestParam String username,@RequestParam String email,@RequestParam String password,Model m){
  if(username.isBlank()||email.isBlank()||password.length()<8){m.addAttribute("error","Enter all fields; password must be at least 8 characters.");return "register";}
  if(users.existsByUsername(username)||users.existsByEmail(email)){m.addAttribute("error","Username or email already exists.");return "register";}
  AppUser u=new AppUser();u.setUsername(username.trim());u.setEmail(email.trim());u.setPassword(encoder.encode(password));u.setRole("USER");users.save(u);audit.log(username,"REGISTER","New user registered");return "redirect:/login?registered";
 }
}
