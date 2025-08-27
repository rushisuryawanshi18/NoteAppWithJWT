package com.task.notesapp.controller;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.notesapp.DTO.AuthResponse;
import com.task.notesapp.DTO.LoginRequest;
import com.task.notesapp.DTO.RegisterRequest;
import com.task.notesapp.entity.User;
import com.task.notesapp.resopsitory.UserRepository;
import com.task.notesapp.service.CustomUserDetailsService;
import com.task.notesapp.util.JwtUtil;



@RestController
@RequestMapping("/auth")
public class AuthController {
	
	@Autowired
	private AuthenticationManager authManager;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private CustomUserDetailsService userDetailsService;
	
	@PostMapping("/register")
	public ResponseEntity<String> register(@RequestBody RegisterRequest request){
		if(userRepo.findByUsername(request.getUsername()).isPresent()) {
			return ResponseEntity.badRequest().body("Username already exists");
		}
		
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(new BCryptPasswordEncoder().encode(request.getPassword()));
		userRepo.save(user);
		
		return ResponseEntity.ok("User registered successfully");
	}
	
	
	
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){
		authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		
		UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
		String token = jwtUtil.generateToken(userDetails.getUsername());
		
		return ResponseEntity.ok(new AuthResponse(token));
	}
	
	

}
