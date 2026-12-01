package com.campusbridge.backend.service;
import com.campusbridge.backend.entity.User;
import com.campusbridge.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.charset.StandardCharsets;
@Service
public class LoginService {
 private final UserRepository users;private final PasswordEncoder encoder;private final String dummyHash;
 public LoginService(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;this.dummyHash=encoder.encode(java.util.UUID.randomUUID().toString());}
 public User login(String studentId,String password){
  if(password.getBytes(StandardCharsets.UTF_8).length>72)throw invalid();
  User u=users.findByStudentId(studentId).orElse(null);
  boolean valid=encoder.matches(password,u==null?dummyHash:u.getPasswordHash());
  if(u==null||!valid)throw invalid();return u;
 }
 private ResponseStatusException invalid(){return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid student ID or password");}
 public User findByEmail(String email){return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
}
