package edu.internet2.tier.shibboleth.admin.ui.security.model;

import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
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