package com.control.service;

import com.control.entity.User;
import com.control.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    final String usrId = "userId";

    @Test
    void findAll_shouldReturnAllUsersFromRepository() {
        User user1 = new User();
        user1.setUsrId("user1");
        User user2 = new User();
        user2.setUsrId("user2");
        List<User> expectedUsers = List.of(user1, user2);

        when(userRepository.findAll()).thenReturn(expectedUsers);

        List<User> result = userService.findAll();

        assertThat(result).containsExactlyElementsOf(expectedUsers);
        verify(userRepository).findAll();
    }

    @Test
    void findByUsrId_whenUserExists_shouldReturnUser() {
        User user = new User();
        user.setUsrId(usrId);
        when(userRepository.findByUsrId(usrId)).thenReturn(user);

        User result = userService.findByUsrId(usrId);

        assertThat(result).isSameAs(user);
        verify(userRepository).findByUsrId(usrId);
    }

    @Test
    void findByUsrId_whenUserDoesNotExist_shouldReturnNull() {
        when(userRepository.findByUsrId("unknown")).thenReturn(null);

        User result = userService.findByUsrId("unknown");

        assertThat(result).isNull();
        verify(userRepository).findByUsrId("unknown");
    }

    @Test
    void registerUser_shouldEncodePasswordAndSaveUser() {
        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.registerUser(usrId, "usrId@example.com", "plainPassword123");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getUsrId()).isEqualTo(usrId);
        assertThat(capturedUser.getEmail()).isEqualTo("usrId@example.com");
        assertThat(capturedUser.getPassword()).isEqualTo("$2a$10$encodedHash");
        assertThat(savedUser).isSameAs(capturedUser);

        verify(passwordEncoder).encode("plainPassword123");
    }

    @Test
    void userExists_whenUserFound_shouldReturnTrue() {
        when(userRepository.findByUsrId(usrId)).thenReturn(new User());

        boolean exists = userService.userExists(usrId);

        assertThat(exists).isTrue();
        verify(userRepository).findByUsrId(usrId);
    }

    @Test
    void userExists_whenUserNotFound_shouldReturnFalse() {
        when(userRepository.findByUsrId("unknown")).thenReturn(null);

        boolean exists = userService.userExists("unknown");

        assertThat(exists).isFalse();
        verify(userRepository).findByUsrId("unknown");
    }
}
