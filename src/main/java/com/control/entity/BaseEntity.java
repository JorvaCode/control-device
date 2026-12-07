package com.control.entity;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Date;

import static org.apache.commons.lang3.StringUtils.left;

public abstract class BaseEntity implements Serializable {

    private static final String SYSTEM = "SYSTEM";
    private static final int USRID_LENGTH = 8;

    public abstract Date getCreateDate();

    public abstract void setCreateDate(Date createDate);

    public abstract String getCreateUser();

    public abstract void setCreateUser(String createUser);

    public abstract Date getLastUpdateDate();

    public abstract void setLastUpdateDate(Date lastUpdateDate);

    public abstract String getLastUpdateUser();

    public abstract void setLastUpdateUser(String lastUpdateUser);

    public void onPrePersist() {
        String user = getUser();
        Date date = new Date();
        setCreateUser(user);
        setCreateDate(date);
        setLastUpdateUser(user);
        setLastUpdateDate(date);
    }

    public void onPreUpdate() {
        String user = getUser();
        Date date = new Date();
        setLastUpdateUser(user);
        setLastUpdateDate(date);
    }

    private String getUser() {
        String user = SYSTEM;
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            user = left(authentication.getName(), USRID_LENGTH);
        }
        return user;
    }

    Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public String toString(String... strings) {
        return "<" + StringUtils.arrayToDelimitedString(strings, " ") + ">";
    }
}
