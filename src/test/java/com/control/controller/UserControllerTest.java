package com.control.controller;

import com.control.dto.UserDto;
import com.control.entity.User;
import com.control.mapper.UserMapper;
import com.control.security.JwtAuthenticationFilter;
import com.control.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        doAnswer(invocation -> {
            HttpServletRequest req = invocation.getArgument(0);
            HttpServletResponse res = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void getAllUsers_whenUsersExist_shouldReturn200AndUserList() throws Exception {
        User user1 = new User();
        user1.setUsrId("user1");
        User user2 = new User();
        user2.setUsrId("user2");
        List<User> users = List.of(user1, user2);

        UserDto dto1 = new UserDto();
        dto1.setUsrId("user1");
        UserDto dto2 = new UserDto();
        dto2.setUsrId("user2");
        List<UserDto> userDtos = List.of(dto1, dto2);

        when(userService.findAll()).thenReturn(users);
        when(userMapper.toDtoList(users)).thenReturn(userDtos);

        mockMvc.perform(get("/user")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].usrId").value("user1"))
                .andExpect(jsonPath("$[1].usrId").value("user2"));

        verify(userService).findAll();
        verify(userMapper).toDtoList(users);
    }

    @Test
    void getAllUsers_whenNoUsersExist_shouldReturn204NoContent() throws Exception {
        when(userService.findAll()).thenReturn(Collections.emptyList());
        when(userMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/user"))
                .andExpect(status().isNoContent());

        verify(userService).findAll();
        verify(userMapper).toDtoList(Collections.emptyList());
    }

    @Test
    void getAllUsers_whenServiceThrowsException_shouldReturn500() throws Exception {
        when(userService.findAll()).thenThrow(new RuntimeException("Database failure"));

        mockMvc.perform(get("/user"))
                .andExpect(status().isInternalServerError());
    }
}
