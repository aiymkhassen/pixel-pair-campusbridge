package com.campusbridge.backend.service;
import com.campusbridge.backend.dto.BuddyResponse;
import com.campusbridge.backend.entity.*;
import com.campusbridge.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class BuddyService {
 private final UserRepository users;
 public BuddyService(UserRepository users){this.users=users;}
 public List<BuddyResponse> findMatches(String email){
  User u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
  return users.findByAvailableAsBuddyTrue().stream().filter(b->!b.getId().equals(u.getId())&&b.getRole()!=Role.ADMIN&&b.getStudentId()!=null&&b.getCourse()!=null&&b.getYearOfStudy()!=null).map(b->new BuddyResponse(b.getId(),b.getFullName(),b.getCourse(),b.getYearOfStudy(),b.getHobbies(),b.getActivities(),score(u,b))).sorted(Comparator.comparingInt(BuddyResponse::matchScore).reversed().thenComparing(BuddyResponse::id)).toList();
 }
 private int score(User a,User b){int score=0;if(a.getCourse()!=null&&a.getCourse().trim().equalsIgnoreCase(b.getCourse().trim()))score+=40;if(a.getYearOfStudy()!=null&&a.getYearOfStudy().equals(b.getYearOfStudy()))score+=20;
  Set<String> x=interests(a.getHobbies(),a.getActivities()),y=interests(b.getHobbies(),b.getActivities());Set<String> union=new HashSet<>(x);union.addAll(y);x.retainAll(y);if(!union.isEmpty())score+=(int)Math.round(40.0*x.size()/union.size());return score;}
 private Set<String> interests(String... values){Set<String> result=new HashSet<>();for(String v:values)if(v!=null)for(String item:v.toLowerCase(Locale.ROOT).split("[,;\n]"))if(!item.isBlank())result.add(item.trim());return result;}
}
