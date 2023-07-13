package edu.internet2.tier.shibboleth.admin.ui.repository;

import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface BeaconEventRepository extends JpaRepository<BeaconEvent, Long> {

    @Query(value = "SELECT be FROM BeaconEvent be WHERE be.eventTime >= :sinceDate")
    List<BeaconEvent> getEventsSince(@Param("sinceDate") Date sinceDate);

}