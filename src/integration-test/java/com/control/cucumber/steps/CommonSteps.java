package com.control.cucumber.steps;

import com.control.cucumber.context.ScenarioContext;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

    @Autowired
    private ScenarioContext scenarioContext;

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        assertThat(scenarioContext.getResponse().getStatusCode().value())
                .as("HTTP status")
                .isEqualTo(expectedStatus);
    }

    @Then("the response should contain a bearer token")
    public void theResponseShouldContainABearerToken() {
        JsonNode body = scenarioContext.getBody();
        String token = body.path("accessToken").asText();

        assertThat(token).as("accessToken").isNotBlank();
        assertThat(body.path("tokenType").asText()).as("tokenType").isEqualTo("Bearer");

        scenarioContext.setAccessToken(token);
    }

    @Then("the response user username should be {string}")
    public void theResponseUserUsernameShouldBe(String expectedUsername) {
        JsonNode body = scenarioContext.getBody();

        assertThat(body.path("user").path("usrId").asText())
                .as("response user username")
                .isEqualTo(expectedUsername);
    }

    @Then("the response body should be {string}")
    public void theResponseBodyShouldBe(String expectedBody) {
        assertThat(scenarioContext.getResponse().getBody())
                .as("response body")
                .isEqualTo(expectedBody);
    }
}
