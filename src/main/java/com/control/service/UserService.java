package com.control.service;

import com.control.entity.User;
import com.control.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return (List<User>) userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findByUsrId(String usrId) {
        return userRepository.findByUsrId(usrId);
    }

    @Transactional
    public User registerUser(String usrId, String email, String password) {
        User user = new User();
        user.setUsrId(usrId);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public boolean userExists(String usrId) {
        return userRepository.findByUsrId(usrId) != null;
    }
}
