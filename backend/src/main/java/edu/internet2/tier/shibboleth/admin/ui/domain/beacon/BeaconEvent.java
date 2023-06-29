package edu.internet2.tier.shibboleth.admin.ui.domain.beacon;

import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

@Entity
@Data
public class BeaconEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private Date eventTime;

    private String eventName;

    public BeaconEvent() {
        eventTime = new Date();
    }

    public BeaconEvent(BeaconEventType eventType) {
        eventTime = new Date();
        this.eventName = eventType.name();
    }
}