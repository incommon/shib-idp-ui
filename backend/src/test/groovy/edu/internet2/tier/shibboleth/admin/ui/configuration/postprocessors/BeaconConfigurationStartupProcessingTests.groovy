package edu.internet2.tier.shibboleth.admin.ui.configuration.postprocessors

import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconConfigurationRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.core.env.Environment

import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

class BeaconConfigurationStartupProcessingTests extends AbstractBaseDataJpaTest {
    @Autowired
    BeaconConfigurationRepository repo

    def 'test'() {
        when:
        def event = mock(ContextRefreshedEvent)
        def appContext = mock(ApplicationContext)
        def env = mock(Environment)
        when(event.getApplicationContext()).thenReturn(appContext)
        when(appContext.getEnvironment()).thenReturn(env)
        when(env.getProperty("shibui.beacon.installationID")).thenReturn(null)
        when(env.getProperty("shibui.beacon.send.cron")).thenReturn(null)

        BeaconConfigurationStartupProcessing testObject = new BeaconConfigurationStartupProcessing().with {
            it.beaconRepo = repo
            it
        }
        testObject.onApplicationEvent(event)

        then:
        BeaconConfiguration bc = repo.getReferenceById(1)
        bc.getInstallationId() != null
        bc.getSendCron() != null
    }
}