package com.campusbridge.backend.service;
import com.campusbridge.backend.dto.*;
import com.campusbridge.backend.entity.User;
import com.campusbridge.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class ProfileService {
 private final UserRepository users;
 public ProfileService(UserRepository users){this.users=users;}
 public ProfileResponse updateProfile(String email,ProfileRequest r){
  User u=find(email);
  if(r.course()==null||r.course().isBlank()||r.course().length()>150||r.yearOfStudy()==null||r.yearOfStudy()<1||r.yearOfStudy()>4)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Valid major and year required");
  if(tooLong(r.hobbies(),1000)||tooLong(r.activities(),1000))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Profile value too long");
  u.setCourse(r.course().trim());u.setYearOfStudy(r.yearOfStudy());
  if(r.availableAsBuddy()!=null)u.setAvailableAsBuddy(r.availableAsBuddy());
  u.setHobbies(r.hobbies());u.setActivities(r.activities());return response(users.save(u));
 }
 private boolean tooLong(String s,int max){return s!=null&&s.length()>max;}
 public ProfileResponse getProfile(String email){return response(find(email));}
 private User find(String email){return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
 public static ProfileResponse response(User u){return new ProfileResponse(u.getId(),u.getFullName(),u.getStudentId(),u.getCourse(),u.getYearOfStudy(),u.isAvailableAsBuddy(),u.getHobbies(),u.getActivities());}
}
