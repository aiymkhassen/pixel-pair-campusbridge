package com.campusbridge.backend.Controller;
import com.campusbridge.backend.entity.*;
import com.campusbridge.backend.repository.UserRepository;
import com.campusbridge.backend.service.ProfileService;
import com.campusbridge.backend.dto.ProfileResponse;
import com.campusbridge.backend.dto.ProfileRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.security.Principal;
import java.util.*;
@RestController
@RequestMapping("/api/admin")
public class AdminController {
 private final UserRepository users;
 private final ProfileService profiles;
 public AdminController(UserRepository users, ProfileService profiles){this.users=users;this.profiles=profiles;}
 private void requireAdmin(Principal p){if(p==null||users.findByEmail(p.getName()).map(User::getRole).orElse(Role.STUDENT)!=Role.ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator access required");}
 @GetMapping("/students") public List<ProfileResponse> students(Principal p){requireAdmin(p);return users.findAll().stream().filter(u->u.getRole()!=Role.ADMIN&&u.getStudentId()!=null).sorted(Comparator.comparing(User::getId).reversed()).map(ProfileService::response).toList();}
 @PutMapping("/students/{id}") public ProfileResponse updateStudent(Principal p,@PathVariable Long id,@Valid @RequestBody ProfileRequest request){
  requireAdmin(p);
  User student=users.findById(id).filter(u->u.getRole()!=Role.ADMIN&&u.getStudentId()!=null).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
  return profiles.updateProfile(student.getEmail(),request);
 }
 @GetMapping("/stats") public Map<String,Long> stats(Principal p){requireAdmin(p);return Map.of("students",users.findAll().stream().filter(u->u.getRole()!=Role.ADMIN&&u.getStudentId()!=null).count());}
}
