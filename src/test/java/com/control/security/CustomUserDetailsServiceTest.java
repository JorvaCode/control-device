package com.control.security;

import com.control.entity.User;
import com.control.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_whenUserExists_shouldReturnUserDetailsWithRoleUser() {
        User domainUser = new User();
        domainUser.setUsrId("jdoe");
        domainUser.setPassword("encodedPassword123");

        when(userService.findByUsrId("jdoe")).thenReturn(domainUser);

        UserDetails result = customUserDetailsService.loadUserByUsername("jdoe");

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("jdoe");
        assertThat(result.getPassword()).isEqualTo("encodedPassword123");
        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");

        verify(userService).findByUsrId("jdoe");
    }

    @Test
    void loadUserByUsername_whenUserNotFound_shouldThrowUsernameNotFoundException() {
        when(userService.findByUsrId("unknown")).thenReturn(null);

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("unknown"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found with username: unknown");

        verify(userService).findByUsrId("unknown");
    }
}
