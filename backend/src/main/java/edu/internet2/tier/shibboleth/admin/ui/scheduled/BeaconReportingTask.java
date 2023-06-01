package edu.internet2.tier.shibboleth.admin.ui.scheduled;

import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "shibui.beacon.enabled", matchIfMissing=true)
@EnableSchedulerLock(defaultLockAtMostFor = "${shibui.maxTask.lockTime:30m}")
public class BeaconReportingTask {
    @Autowired
    IBeaconDataService dataService;

    @Autowired
    @Qualifier("beaconEndpointUrl")
    private List<URL> endpointUrls;

    @Scheduled(cron="#{@getBeaconCronValue}")
    @SchedulerLock(name = "sendBeaconData")
    @Transactional(readOnly = true)
    public void sendBeaconData() {
        endpointUrls.forEach(url -> {
            try {
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json; utf-8");
                con.setRequestProperty("Accept", "application/json");
                con.setDoOutput(true);
                try(OutputStream os = con.getOutputStream()){
                    byte[] input = dataService.getBeaconData().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }
}