package com.cybertrace.service;
import com.cybertrace.repository.UserRepository; import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service; import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
@Service public class CustomUserDetailsService implements UserDetailsService {
 private final UserRepository users; public CustomUserDetailsService(UserRepository u){users=u;}
 public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
  var u=users.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("User not found"));
  return new org.springframework.security.core.userdetails.User(u.getUsername(),u.getPassword(),List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole())));
 }
}
