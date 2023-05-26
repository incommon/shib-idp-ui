package edu.internet2.tier.shibboleth.admin.ui.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.internet2.tier.shibboleth.admin.ui.scheduled.BeaconReportingTask;
import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile({"dev", "very-dangerous"})
@RestController
@RequestMapping(value = "/api/beacon")
public class BeaconController {
    @Autowired
    BeaconReportingTask beaconReporter;

    @Autowired
    private IBeaconDataService service;

    @GetMapping(value = "/detail")
    public ResponseEntity<?> getDetail() throws JsonProcessingException {
        return ResponseEntity.ok(service.getBeaconData());
    }

    @PostMapping("/send")
    public ResponseEntity<?> forceSendBeaconData() {
        beaconReporter.sendBeaconData();
        return ResponseEntity.ok("Manual push of beacon data completed");
    }
}