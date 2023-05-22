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
@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { "username", "login" }) })
public class UserLoginRecord {
    @Id
    @GeneratedValue
    private Long id;

    private String username;

    private String login;

    private Date loginDate;

    public UserLoginRecord() {
    }

    public UserLoginRecord(String username, Date loginDate, String formattedDate) {
        this.username = username;
        this.login = formattedDate;
        this.loginDate = loginDate;
    }
}