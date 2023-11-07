package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.Setter;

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