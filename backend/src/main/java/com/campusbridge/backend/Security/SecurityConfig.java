package com.campusbridge.backend.Security;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.*;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.cors.*;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.DispatcherType;
import java.util.*;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
 @Bean public SecurityContextRepository securityContextRepository(){return new HttpSessionSecurityContextRepository();}
 @Bean public CsrfTokenRepository csrfTokenRepository(){return new HttpSessionCsrfTokenRepository();}
 @Bean public SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
  http.cors(c->{}).csrf(c->c.csrfTokenRepository(csrfTokenRepository())).securityContext(c->c.securityContextRepository(securityContextRepository()))
   .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->res.sendError(401)))
   .authorizeHttpRequests(a->a.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll().requestMatchers("/api/hello","/api/auth/csrf","/api/auth/register","/api/auth/login").permitAll().requestMatchers("/api/languages/**","/api/guide/**").denyAll().requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated());
  return http.build();
 }
 @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean public CorsConfigurationSource corsConfigurationSource(@Value("${campus.frontend.origin:http://localhost:5500}") String origin){
  CorsConfiguration c=new CorsConfiguration();c.setAllowedOrigins(List.of(origin));c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Content-Type","X-CSRF-TOKEN","X-XSRF-TOKEN"));c.setAllowCredentials(true);UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/api/**",c);return s;
 }
}
