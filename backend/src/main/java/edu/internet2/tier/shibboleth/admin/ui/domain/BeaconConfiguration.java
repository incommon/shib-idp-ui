package edu.internet2.tier.shibboleth.admin.ui.domain;

import lombok.Data;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Transient;
import javax.persistence.Version;

@Data
@Entity
public class BeaconConfiguration {
    @Id
    private int id = 1;

    private String installationId;

    private String sendCron;

    @Version
    private Long version;

    // Comma separated list of the auth mechanisms used.
    @Setter
    @Transient
    private static String authMechanisms = "unset";

    public static String getAuthMechanisms() {
        return authMechanisms;
    }

    /**
     * enforce that id will only ever be 1
     */
    public void setId(int ignored) {
        this.id = 1;
    }
}