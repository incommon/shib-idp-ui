package edu.internet2.tier.shibboleth.admin.ui.scheduled;

import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@ConditionalOnProperty(name = "shibui.beacon.enabled", matchIfMissing=true)
@EnableSchedulerLock(defaultLockAtMostFor = "${shibui.maxTask.lockTime:30m}")
public class BeaconReportingTask {
    @Autowired
    IBeaconDataService dataService;

    @Scheduled(cron="#{@getBeaconCronValue}")
    @SchedulerLock(name = "generateEntityDescriptorFiles")
    @Transactional(readOnly = true)
    public void generateEntityDescriptorFiles() {

    }
}