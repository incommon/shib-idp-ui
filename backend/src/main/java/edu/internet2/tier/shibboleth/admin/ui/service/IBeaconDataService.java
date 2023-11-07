package edu.internet2.tier.shibboleth.admin.ui.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;

import java.util.Map;

public interface IBeaconDataService {
    String getBeaconData() throws JsonProcessingException;

    Map<String, Long> getBeaconEvents();

    void addBeaconEvent(BeaconEvent event);

    void addEntityDescEnabledEvent();
}