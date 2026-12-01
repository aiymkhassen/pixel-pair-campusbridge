package com.campusbridge.backend.Controller;
import com.campusbridge.backend.dto.*;
import com.campusbridge.backend.entity.User;
import com.campusbridge.backend.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import java.security.Principal;
import java.util.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
 private final RegistrationService registration;private final LoginService login;private final SecurityContextRepository contexts;private final CsrfTokenRepository csrfTokens;
 public AuthController(RegistrationService registration,LoginService login,SecurityContextRepository contexts,CsrfTokenRepository csrfTokens){this.registration=registration;this.login=login;this.contexts=contexts;this.csrfTokens=csrfTokens;}
 @GetMapping("/csrf") public CsrfToken csrf(CsrfToken token){return token;}
 @PostMapping("/register") public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request){
  User u=registration.register(request);return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterResponse(u.getId(),u.getFullName(),u.getStudentId(),u.getRole().name()));
 }
 @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest request,HttpServletRequest req,HttpServletResponse res){
  User u=login.login(request.studentId(),request.password());
  req.getSession(true);req.changeSessionId();csrfTokens.saveToken(null,req,res);
  var context=SecurityContextHolder.createEmptyContext();
  context.setAuthentication(new UsernamePasswordAuthenticationToken(u.getEmail(),null,List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name()))));
  SecurityContextHolder.setContext(context);contexts.saveContext(context,req,res);
  return response(u,"Login successful");
 }
 @GetMapping("/me") public LoginResponse me(Principal principal){return response(login.findByEmail(principal.getName()),"Authenticated user");}
 @PostMapping("/logout") public Map<String,String> logout(HttpServletRequest req,HttpServletResponse res){
  var session=req.getSession(false);if(session!=null)session.invalidate();SecurityContextHolder.clearContext();contexts.saveContext(SecurityContextHolder.createEmptyContext(),req,res);return Map.of("message","Logout successful");
 }
 private LoginResponse response(User u,String message){return new LoginResponse(u.getId(),u.getFullName(),u.getStudentId(),u.getRole().name(),message);}
}
