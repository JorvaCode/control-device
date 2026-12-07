package com.control.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.util.Date;

@Entity
@Table(name = "TCD01_USR", schema = "CD")
@Getter
@Setter
public class User extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "CD01_USR_K")
    private long id;
    @Column(name = "CD01_USRID_C")
    private String usrId;
    @Column(name = "CD01_PWD_C")
    private String password;
    @Column(name = "CD01_EMAIL_C")
    private String email;
    @Column(name = "CD01_CREATE_S", updatable = false)
    private Date createDate;
    @Column(name = "CD01_CREATE_USER_C", updatable = false)
    private String createUser;
    @Column(name = "CD01_LAST_UPDT_S")
    private Date lastUpdateDate;
    @Column(name = "CD01_LAST_UPDT_USER_C")
    private String lastUpdateUser;

    @Override
    @PrePersist
    public void onPrePersist() {
        super.onPrePersist();
    }

    @Override
    @PreUpdate
    public void onPreUpdate() {
        super.onPreUpdate();
    }

}
