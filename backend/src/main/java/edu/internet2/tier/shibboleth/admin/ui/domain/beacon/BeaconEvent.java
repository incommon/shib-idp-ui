package edu.internet2.tier.shibboleth.admin.ui.domain.beacon;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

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