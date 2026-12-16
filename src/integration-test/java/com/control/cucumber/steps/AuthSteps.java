package com.control.cucumber.steps;

import com.control.cucumber.context.ScenarioContext;
import com.control.cucumber.support.ApiClient;
import com.control.dto.LoginRequest;
import com.control.dto.RegisterRequest;
import com.control.entity.User;
import com.control.repository.UserRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthSteps {

    @Autowired
    private ApiClient apiClient;

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Given("no user is registered with username {string}")
    public void noUserIsRegisteredWithUsername(String username) {
        assertThat(userRepository.findByUsrId(username))
                .as("user with username %s should not exist", username)
                .isNull();
    }

    @Given("a user is registered with username {string} and password {string}")
    public void aUserIsRegisteredWithUsernameAndPassword(String username, String password) {
        User user = new User();
        user.setUsrId(username);
        user.setEmail(username + "@test.com");
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);
    }

    @When("I register with username {string}, email {string} and password {string}")
    public void iRegisterWithUsernameEmailAndPassword(String username, String email, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setPassword(password);

        scenarioContext.setResponse(apiClient.postJson("/api/auth/register", request, null));
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWithUsernameAndPassword(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);

        scenarioContext.setResponse(apiClient.postJson("/api/auth/login", request, null));
    }
}
