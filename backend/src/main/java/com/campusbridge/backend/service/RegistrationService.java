package com.campusbridge.backend.service;
import com.campusbridge.backend.entity.*;
import com.campusbridge.backend.dto.RegisterRequest;
import com.campusbridge.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.nio.charset.StandardCharsets;
@Service
public class RegistrationService {
 private final UserRepository users;
 private final PasswordEncoder encoder;
 public RegistrationService(UserRepository users, PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 public User register(RegisterRequest r){
  if(r.password().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password exceeds 72 UTF-8 bytes");
  if(users.findByStudentId(r.studentId()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Student ID already registered");
  User u=new User();
  u.setStudentId(r.studentId());u.setFullName(r.fullName().trim());
  // Legacy non-null email column and internal principal; not a real email address.
  u.setEmail(r.studentId()+"@campusbridge.invalid");
  u.setPasswordHash(encoder.encode(r.password()));u.setRole(Role.STUDENT);
  u.setCourse(r.course().trim());u.setYearOfStudy(r.yearOfStudy());
  u.setHobbies(r.hobbies());u.setActivities(r.activities());u.setAvailableAsBuddy(true);
  try{return users.saveAndFlush(u);}catch(DataIntegrityViolationException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Student ID already registered");}
 }
}
