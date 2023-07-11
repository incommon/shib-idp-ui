package edu.internet2.tier.shibboleth.admin.ui.security.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.Date;

@Data
@Entity
public class UserLoginRecord {
    @Id
    @GeneratedValue
    private Long id;

    private String username;

    private Date loginDate;

    public UserLoginRecord() {
    }

    public UserLoginRecord(String username) {
        this.username = username;
        this.loginDate = new Date();
    }
}