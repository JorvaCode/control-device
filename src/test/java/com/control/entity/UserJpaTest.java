package com.control.entity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void persistAndUpdate_shouldTriggerJpaLifecycleCallbacks() {
        User user = new User();
        user.setUsrId("jdoe");
        user.setPassword("hashedPwd");
        user.setEmail("jdoe@example.com");

        User saved = entityManager.persistFlushFind(user);

        assertThat(saved.getId()).isPositive();
        assertThat(saved.getCreateUser()).isEqualTo("SYSTEM");
        assertThat(saved.getCreateDate()).isNotNull();
    }
}
