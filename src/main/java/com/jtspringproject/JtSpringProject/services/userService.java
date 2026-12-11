package com.jtspringproject.JtSpringProject.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jtspringproject.JtSpringProject.dao.userDao;
import com.jtspringproject.JtSpringProject.models.User;

@Service
public class userService {
	private final userDao userDao;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	public userService(userDao userDao, PasswordEncoder passwordEncoder) {
		this.userDao = userDao;
		this.passwordEncoder = passwordEncoder;
	}

	public List<User> getUsers() {
		return this.userDao.getAllUser();
	}

	public User addUser(User user) {
		try {
			if (user.getPassword() != null) {
				user.setPassword(passwordEncoder.encode(user.getPassword()));
			}
			return this.userDao.saveUser(user);
		} catch (DataIntegrityViolationException e) {
			throw new IllegalStateException("Unable to create user due to data integrity constraints.", e);
		}
	}

	public boolean checkUserExists(String username) {
		return this.userDao.userExists(username);
	}

	public User getUserByUsername(String username) {
		return userDao.getUserByUsername(username);
	}

	public User getUserById(int id) {
		return this.userDao.getUserById(id);
	}

	public User updateUserProfile(String authenticatedUsername, String username, String email, String password, String address) {
		User existingUser = this.userDao.getUserByUsername(authenticatedUsername);
		if (existingUser == null) {
			return null;
		}

		if (!existingUser.getUsername().equals(username)) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Username cannot be changed.");
		}
		if (email == null || email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || address == null || address.length() > 255 || (password != null && !password.trim().isEmpty() && (password.length() < 12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid profile details");
        }
        existingUser.setEmail(email);
		existingUser.setAddress(address);

		if (password != null && !password.trim().isEmpty()) {
			existingUser.setPassword(passwordEncoder.encode(password));
		}

		return this.userDao.saveUser(existingUser);
	}

}
