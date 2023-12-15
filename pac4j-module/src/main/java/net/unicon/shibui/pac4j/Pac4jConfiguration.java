package net.unicon.shibui.pac4j;

import com.google.common.collect.Lists;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.UserRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import lombok.extern.slf4j.Slf4j;
import net.unicon.shibui.pac4j.authenticator.ShibuiPac4JHeaderClientAuthenticator;
import org.pac4j.core.client.Clients;
import org.pac4j.core.config.Config;
import org.pac4j.core.context.WebContext;
import org.pac4j.core.context.session.SessionStore;
import org.pac4j.core.matching.matcher.PathMatcher;
import org.pac4j.core.profile.ProfileManager;
import org.pac4j.core.profile.factory.ProfileManagerFactory;
import org.pac4j.http.client.direct.HeaderClient;
import org.pac4j.springframework.security.profile.SpringSecurityProfileManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.ErrorPageRegistrar;
import org.springframework.boot.web.server.ErrorPageRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;

/**
 * Configuration setup here following readme from - https://github.com/pac4j/spring-security-pac4j/tree/9.0.x and https://github.com/pac4j/jee-pac4j/tree/7.1.x
 * NOTE: matchers are now done as part of the config and have been moved over from the Pac4jSpringSecurityConfig.java class of this package
 * @see http://www.pac4j.org/docs/config.html
 */
@SpringBootConfiguration
@ConditionalOnProperty(name = "shibui.pac4j-enabled", havingValue = "true")
@Slf4j
@Import({ Pac4jSpringSecurityConfig.class })
public class Pac4jConfiguration {
    public final static String PAC4J_CLIENT_NAME = "shibUIAuthClient";
    
    @Autowired
    private UserService userService;
    
    /**
     * Custom class that ensures we add the user's roles to the information when doing SAML2 auth
     */
    @Bean
    public LocalUserProfileAuthorizationGenerator saml2ModelAuthorizationGenerator(UserRepository userRepository) {
        return new LocalUserProfileAuthorizationGenerator(userRepository);
    }
    
    @Bean(name = "pac4j-config")
    public Config pac4jConfig(final Pac4jConfigurationProperties pac4jConfigProps, final LocalUserProfileAuthorizationGenerator saml2ModelAuthorizationGenerator) {
        log.info("**** Configuring PAC4J ");
        final Config config = new Config();
        final Clients clients = new Clients(pac4jConfigProps.getCallbackUrl());
        
        // configure the matcher for bypassing auth checks
        PathMatcher pm = new PathMatcher();
        pm.setExcludedPaths(Lists.newArrayList("/favicon.ico", "/unsecured/**/*", "/assets/**/*.png", "/static/**/*"));
        config.addMatcher("exclude-paths-matcher", pm);
        config.setProfileManagerFactory(new ProfileManagerFactory() {
            @Override
            public ProfileManager apply(WebContext webContext, SessionStore sessionStore) {
                return new SpringSecurityProfileManager(webContext, sessionStore);
            }
        });

        // Configure the client
        switch (pac4jConfigProps.getTypeOfAuth()) {
        case "HEADER": {
            log.info("**** Configuring PAC4J Header Client");
            HeaderClient headerClient = new HeaderClient(pac4jConfigProps.getAuthenticationHeader(), new ShibuiPac4JHeaderClientAuthenticator(userService));
            headerClient.setName(PAC4J_CLIENT_NAME);
            clients.setClients(headerClient);
            break;
        }
        case "SAML2":
        default:
            log.info("**** Configuring PAC4J SAML2");
            final ShibuiSAML2Client saml2Client = new ShibuiSAML2Client(pac4jConfigProps, userService);
            saml2Client.setName(PAC4J_CLIENT_NAME);
            saml2Client.addAuthorizationGenerator(saml2ModelAuthorizationGenerator);
            saml2Client.setCallbackUrl(pac4jConfigProps.getCallbackUrl());
            saml2Client.init();

            clients.setClients(saml2Client);
            break;
        }
        config.setClients(clients);
        return config;
    }

    @Bean
    public ErrorPageRegistrar errorPageRegistrar() {
        return this::registerErrorPages;
    }

    private void registerErrorPages(ErrorPageRegistry registry) {
        registry.addErrorPages(new ErrorPage(HttpStatus.UNAUTHORIZED, "/unsecured/error.html"));
        registry.addErrorPages(new ErrorPage(HttpStatus.FORBIDDEN, "/unsecured/error.html"));
    }
}