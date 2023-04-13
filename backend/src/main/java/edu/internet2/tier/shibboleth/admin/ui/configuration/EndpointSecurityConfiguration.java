package edu.internet2.tier.shibboleth.admin.ui.configuration;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * @author Bill Smith (wsmith@unicon.net)
 */
@SpringBootConfiguration
@EnableMethodSecurity(
        prePostEnabled = true,
        securedEnabled = true,
        jsr250Enabled = true)
public class EndpointSecurityConfiguration {
}