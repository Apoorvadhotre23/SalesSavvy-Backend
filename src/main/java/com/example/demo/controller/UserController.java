package com.example.demo.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.UpdateProfileDTO;
import com.example.demo.dto.UserProfileDTO;
import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {
	
	private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    
	  @GetMapping("/me")
	    public ResponseEntity<?> getMyProfile(
	            HttpServletRequest request) {

	        Users user = (Users) request.getAttribute("authenticatedUser");

	        if (user == null) {
	            return ResponseEntity
	                    .status(HttpStatus.UNAUTHORIZED)
	                    .body("Please login first");
	        }

	        UserProfileDTO profile = new UserProfileDTO(
	                user.getUserId(),
	                user.getUsername(),
	                user.getEmail(),
	                user.getRole().name()
	        );

	        return ResponseEntity.ok(profile);
	  }
	  
	  
	  @PutMapping("/me")
	    public ResponseEntity<?> updateMyProfile(
	            @RequestBody UpdateProfileDTO updateProfileDTO,
	            HttpServletRequest request) {

	        Users user = (Users) request.getAttribute("authenticatedUser");

	        if (user == null) {
	            return ResponseEntity
	                    .status(HttpStatus.UNAUTHORIZED)
	                    .body("Please login first");
	        }

	        String username = updateProfileDTO.username() == null
	                ? ""
	                : updateProfileDTO.username().trim();

	        String email = updateProfileDTO.email() == null
	                ? ""
	                : updateProfileDTO.email().trim();

	        if (username.isBlank() || email.isBlank()) {
	            return ResponseEntity
	                    .badRequest()
	                    .body("Username and email are required");
	        }

	        Optional<Users> existingUsername =
	                userRepository.findByUsername(username);

	        if (existingUsername.isPresent()
	                && existingUsername.get().getUserId() != user.getUserId()) {
	            return ResponseEntity
	                    .status(HttpStatus.CONFLICT)
	                    .body("Username is already taken");
	        }

	        Optional<Users> existingEmail =
	                userRepository.findByEmail(email);

	        if (existingEmail.isPresent()
	                && existingEmail.get().getUserId() != user.getUserId()) {
	            return ResponseEntity
	                    .status(HttpStatus.CONFLICT)
	                    .body("Email is already in use");
	        }

	        user.setUsername(username);
	        user.setEmail(email);

	        Users updatedUser = userRepository.save(user);

	        UserProfileDTO updatedProfile = new UserProfileDTO(
	                updatedUser.getUserId(),
	                updatedUser.getUsername(),
	                updatedUser.getEmail(),
	                updatedUser.getRole().name()
	        );

	        return ResponseEntity.ok(updatedProfile);
	    }

}
