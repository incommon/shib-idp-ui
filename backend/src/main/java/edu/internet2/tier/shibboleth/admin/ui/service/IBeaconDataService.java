package edu.internet2.tier.shibboleth.admin.ui.service;

import com.fasterxml.jackson.core.JsonProcessingException;

public interface IBeaconDataService {
    String getBeaconData() throws JsonProcessingException;
}