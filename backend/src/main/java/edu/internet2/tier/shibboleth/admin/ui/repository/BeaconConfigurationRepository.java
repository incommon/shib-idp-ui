package edu.internet2.tier.shibboleth.admin.ui.repository;

import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeaconConfigurationRepository extends JpaRepository<BeaconConfiguration, Integer> {

}