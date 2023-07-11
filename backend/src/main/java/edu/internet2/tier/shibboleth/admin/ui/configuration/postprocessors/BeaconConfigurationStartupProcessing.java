package edu.internet2.tier.shibboleth.admin.ui.configuration.postprocessors;

import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconConfigurationRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * This approach for running logic waits until after the Spring context has been initialized.
 * We will always use an ID of 1 for the beaconConfiguration, so if the data doesn't exist, we can try to write the data. If the
 * data exists, we don't need to do anything.
 *
 * Because multiple instances could be starting at the same time, we must account for a save "losing" to another entity - that's ok
 * and if we get an exception because the entity with the id already exists, we can just bail out.
 */
@Component
public class BeaconConfigurationStartupProcessing {
    @Autowired
    BeaconConfigurationRepository beaconRepo;

    @EventListener
    @Transactional
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // If there is nothing in the db, create the entry to use going forward
        if (beaconRepo.count() == 0) {
            String appId = event.getApplicationContext().getEnvironment().getProperty("shibui.beacon.installationID");
            BeaconConfiguration bc = new BeaconConfiguration();
            bc.setInstallationId(StringUtils.isBlank(appId) ? UUID.randomUUID().toString() : appId);

            String cronDef = event.getApplicationContext().getEnvironment().getProperty("shibui.beacon.send.cron");

            // If not set, set a random time between 12AM-4AM
            if (StringUtils.isBlank(cronDef)) {
                int randomMin = ThreadLocalRandom.current().nextInt(0, 60);
                int randomHour = ThreadLocalRandom.current().nextInt(0, 5);
                cronDef = "" + randomMin + " " + randomHour + " * * * *";
            }

            bc.setSendCron(cronDef);

            try {
                beaconRepo.save(bc);
            }
            catch (EntityExistsException ignore) {
                // Race between startup instances - as long as one of them won...
            }
        }
        // if the entry exists, check that the cron timing hasn't changed
        else {
            String cronDef = event.getApplicationContext().getEnvironment().getProperty("shibui.beacon.send.cron");
            if (StringUtils.isNotBlank(cronDef)) {
                BeaconConfiguration bc = beaconRepo.getReferenceById(1);
                if (StringUtils.isNotBlank(cronDef) && !cronDef.equals(bc.getSendCron())) {
                    bc.setSendCron(cronDef);
                    beaconRepo.save(bc);
                }
            }
        }
    }
}