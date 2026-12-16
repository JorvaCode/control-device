package com.control.cucumber.steps;

import com.control.cucumber.context.ScenarioContext;
import com.control.cucumber.support.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class UserSteps {

    @Autowired
    private ApiClient apiClient;

    @Autowired
    private ScenarioContext scenarioContext;

    @When("I request the user list without a token")
    public void iRequestTheUserListWithoutAToken() {
        scenarioContext.setResponse(apiClient.get("/user", null));
    }

    @When("I request the user list with a valid token")
    public void iRequestTheUserListWithAValidToken() {
        String token = scenarioContext.getAccessToken();

        assertThat(token).as("a bearer token is required for this step").isNotBlank();

        scenarioContext.setResponse(apiClient.get("/user", token));
    }

    @When("I request the user list with an invalid token")
    public void iRequestTheUserListWithAnInvalidToken() {
        scenarioContext.setResponse(apiClient.get("/user", "invalid.jwt.token"));
    }

    @Then("the response should contain a user with username {string}")
    public void theResponseShouldContainAUserWithUsername(String username) {
        JsonNode body = scenarioContext.getBody();

        assertThat(body.isArray()).as("response should be a JSON array").isTrue();

        List<String> usernames = new ArrayList<>();
        body.forEach(user -> usernames.add(user.path("usrId").asText()));

        assertThat(usernames)
                .as("response users")
                .contains(username);
    }
}
