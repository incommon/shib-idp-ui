package edu.internet2.tier.shibboleth.admin.ui.domain;

import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Id;

@Data
@Entity
public class BeaconConfiguration {
    @Id
    private int id = 1;

    private String installationId;

    private String sendCron;

    /**
     * enforce that id will only ever be 1
     */
    public void setId(int ignored) {
        this.id = 1;
    }
}