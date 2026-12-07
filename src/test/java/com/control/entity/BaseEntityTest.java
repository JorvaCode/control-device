package com.control.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class BaseEntityTest {

    // Concrete subclass to test the abstract BaseEntity
    static class TestEntity extends BaseEntity {
        private Date createDate;
        private String createUser;
        private Date lastUpdateDate;
        private String lastUpdateUser;

        @Override
        public Date getCreateDate() {
            return createDate;
        }

        @Override
        public void setCreateDate(Date createDate) {
            this.createDate = createDate;
        }

        @Override
        public String getCreateUser() {
            return createUser;
        }

        @Override
        public void setCreateUser(String createUser) {
            this.createUser = createUser;
        }

        @Override
        public Date getLastUpdateDate() {
            return lastUpdateDate;
        }

        @Override
        public void setLastUpdateDate(Date lastUpdateDate) {
            this.lastUpdateDate = lastUpdateDate;
        }

        @Override
        public String getLastUpdateUser() {
            return lastUpdateUser;
        }

        @Override
        public void setLastUpdateUser(String lastUpdateUser) {
            this.lastUpdateUser = lastUpdateUser;
        }
    }

    private TestEntity entity;

    @BeforeEach
    void setUp() {
        entity = new TestEntity();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --- onPrePersist TESTS ---

    @Test
    void onPrePersist_whenNoAuthentication_shouldSetSystemUserAndDates() {
        entity.onPrePersist();

        assertThat(entity.getCreateUser()).isEqualTo("SYSTEM");
        assertThat(entity.getLastUpdateUser()).isEqualTo("SYSTEM");
        assertThat(entity.getCreateDate()).isNotNull();
        assertThat(entity.getLastUpdateDate()).isEqualTo(entity.getCreateDate());
    }

    @Test
    void onPrePersist_whenAuthenticatedUser_shouldSetUsernameAndDates() {
        var auth = new UsernamePasswordAuthenticationToken("jdoe", "password", AuthorityUtils.NO_AUTHORITIES);
        SecurityContextHolder.getContext().setAuthentication(auth);

        entity.onPrePersist();

        assertThat(entity.getCreateUser()).isEqualTo("jdoe");
        assertThat(entity.getLastUpdateUser()).isEqualTo("jdoe");
        assertThat(entity.getCreateDate()).isNotNull();
        assertThat(entity.getLastUpdateDate()).isNotNull();
    }

    @Test
    void onPrePersist_whenUsernameExceeds8Chars_shouldTruncateTo8Chars() {
        var auth = new UsernamePasswordAuthenticationToken("verylongusername", "password", AuthorityUtils.NO_AUTHORITIES);
        SecurityContextHolder.getContext().setAuthentication(auth);

        entity.onPrePersist();

        assertThat(entity.getCreateUser()).isEqualTo("verylong");
        assertThat(entity.getLastUpdateUser()).isEqualTo("verylong");
    }

    @Test
    void onPrePersist_whenAnonymousAuthentication_shouldFallbackToSystem() {
        var anonAuth = new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonAuth);

        entity.onPrePersist();

        assertThat(entity.getCreateUser()).isEqualTo("SYSTEM");
        assertThat(entity.getLastUpdateUser()).isEqualTo("SYSTEM");
    }

    @Test
    void onPrePersist_whenNotAuthenticated_shouldFallbackToSystem() {
        var unauthenticated = new TestingAuthenticationToken("jdoe", "password");
        unauthenticated.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(unauthenticated);

        entity.onPrePersist();

        assertThat(entity.getCreateUser()).isEqualTo("SYSTEM");
        assertThat(entity.getLastUpdateUser()).isEqualTo("SYSTEM");
    }

    // --- onPreUpdate TESTS ---

    @Test
    void onPreUpdate_shouldOnlyUpdateLastUpdateFieldsAndPreserveCreateFields() {
        Date initialDate = new Date(100000L);
        entity.setCreateUser("creator1");
        entity.setCreateDate(initialDate);

        var auth = new UsernamePasswordAuthenticationToken("updater1", "password", AuthorityUtils.NO_AUTHORITIES);
        SecurityContextHolder.getContext().setAuthentication(auth);

        entity.onPreUpdate();

        assertThat(entity.getCreateUser()).isEqualTo("creator1");
        assertThat(entity.getCreateDate()).isEqualTo(initialDate);
        assertThat(entity.getLastUpdateUser()).isEqualTo("updater1");
        assertThat(entity.getLastUpdateDate()).isAfter(initialDate);
    }

    // --- toString TESTS ---

    @Test
    void toStringVarargs_shouldFormatValuesInsideAngleBrackets() {
        assertThat(entity.toString("device1", "ACTIVE", "online")).isEqualTo("<device1 ACTIVE online>");
        assertThat(entity.toString(new String[0])).isEqualTo("<>");
    }
}
