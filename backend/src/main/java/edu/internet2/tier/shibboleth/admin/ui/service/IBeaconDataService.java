package edu.internet2.tier.shibboleth.admin.ui.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;

public interface IBeaconDataService {
    String getBeaconData() throws JsonProcessingException;

    void addBeaconEvent(BeaconEvent event);

    void addEntityDescEnabledEvent();
}