package edu.internet2.tier.shibboleth.admin.ui.repository;

import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeaconEventRepository extends JpaRepository<BeaconEvent, Long> {
}