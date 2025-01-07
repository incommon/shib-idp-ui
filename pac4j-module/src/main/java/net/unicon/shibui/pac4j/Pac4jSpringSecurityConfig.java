package net.unicon.shibui.pac4j;

import edu.internet2.tier.shibboleth.admin.ui.configuration.EmailConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.configuration.SpringSecurityConfig;
import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService;
import edu.internet2.tier.shibboleth.admin.ui.security.service.IRolesService;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import edu.internet2.tier.shibboleth.admin.ui.service.EmailService;
import jakarta.servlet.Filter;
import org.apache.commons.lang3.StringUtils;
import org.pac4j.core.authorization.authorizer.DefaultAuthorizers;
import org.pac4j.core.config.Config;
import org.pac4j.core.matching.matcher.Matcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Optional;

import static net.unicon.shibui.pac4j.Pac4jConfiguration.PAC4J_CLIENT_NAME;

/**
 * Must generate a {@link org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer} object in order
 * for this class to override the {@link SpringSecurityConfig} behaviors.
 */
@Configuration
@AutoConfigureOrder(-1)
@ConditionalOnProperty(name = "shibui.pac4j-enabled", havingValue = "true")
@EnableWebSecurity
@AutoConfigureAfter(EmailConfiguration.class)
public class Pac4jSpringSecurityConfig {
    @Value("${shibui.roles.authenticated}")
    private String[] acceptedAuthenticationRoles;
    private final Config config;
    private final Optional<EmailService> emailService;
    private final IGroupService groupService;
    private final Pac4jConfigurationProperties pac4jConfigurationProperties;
    private final IRolesService rolesService;
    private final UserService userService;

    public Pac4jSpringSecurityConfig(final Config config, UserService userService,
                    IRolesService rolesService, Optional<EmailService> emailService,
                    Pac4jConfigurationProperties pac4jConfigurationProperties, IGroupService groupService) {
        this.config = config;
        this.userService = userService;
        this.rolesService = rolesService;
        this.emailService = emailService;
        this.groupService = groupService;
        this.pac4jConfigurationProperties = pac4jConfigurationProperties;
        BeaconConfiguration.setAuthMechanisms("Pac4J - SAML2 provider");
    }

    @Bean
    public AuditorAware<String> pac4jAuditorAware() {
        return new Pac4jAuditorAware();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests().requestMatchers(new AntPathRequestMatcher("/unsecured/**/*"),
                                                     new AntPathRequestMatcher("/entities*"),
                                                     new AntPathRequestMatcher("/entities/*"),
                                                     new AntPathRequestMatcher("/entities/**"),
                                                     new AntPathRequestMatcher("/favicon.ico"),
                                                     new AntPathRequestMatcher("/assets/**/*.png"),
                                                     new AntPathRequestMatcher("/static/**/*"),
                                                     new AntPathRequestMatcher("/**/*.css")).permitAll()
            .anyRequest().hasAnyRole(acceptedAuthenticationRoles)
            .and().exceptionHandling().accessDeniedHandler((request, response, accessDeniedException) -> response.sendRedirect("/unsecured/error.html"));

        // If the post logout URL is configured, setup the logout filter
        if (StringUtils.isNotEmpty(pac4jConfigurationProperties.getPostLogoutURL())) {
            final ShibuiLogoutFilter logoutFilter = new ShibuiLogoutFilter(config);
            logoutFilter.setLocalLogout(Boolean.TRUE);
            logoutFilter.setCentralLogout(Boolean.TRUE);
            logoutFilter.setDefaultUrl(pac4jConfigurationProperties.getPostLogoutURL());
            logoutFilter.setDestroySession(true);
            http.securityMatcher("/login").addFilterBefore((Filter) logoutFilter, BasicAuthenticationFilter.class);
        }

        // add correct auth filter
        switch (pac4jConfigurationProperties.getTypeOfAuth()) {
        case "SAML2":
            String callbackSuffix = pac4jConfigurationProperties.getCallbackSuffix();
            ShibuiCallbackFilter callbackFilter = new ShibuiCallbackFilter(this.config, callbackSuffix);
            http.securityMatcher(callbackSuffix +"*").addFilterBefore(callbackFilter, BasicAuthenticationFilter.class);
            break;
        case "HEADER":
            final SecurityFilter securityFilterForHeader = new SecurityFilter(this.config, PAC4J_CLIENT_NAME);
            securityFilterForHeader.setMatchers("exclude-paths-matcher");
            http.securityMatcher("/**").addFilterBefore(securityFilterForHeader, BasicAuthenticationFilter.class);
            break;
        }

        // adding the authorizer bypasses the default behavior of checking CSRF in Pac4J's default securitylogic+defaultauthorizationchecker
        http.securityMatcher("/**").addFilterBefore(new SecurityFilter(this.config, PAC4J_CLIENT_NAME, DefaultAuthorizers.IS_AUTHENTICATED), BasicAuthenticationFilter.class);

        // add the new user filter
        http.addFilterAfter(new AddNewUserFilter(pac4jConfigurationProperties, userService, rolesService, getPathMatcher("exclude-paths-matcher"), groupService, emailService), SecurityFilter.class);

        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.ALWAYS);
        http.csrf().disable();
        http.headers().frameOptions().disable();
        return http.build();
    }

    private Matcher getPathMatcher(String name) {
        return config.getMatchers().get(name);
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        firewall.setAllowUrlEncodedDoubleSlash(true);
        firewall.setAllowSemicolon(true);

        return (web) -> web.ignoring().requestMatchers(new AntPathRequestMatcher("/unsecured/**/*"),
                                                       new AntPathRequestMatcher("/entities*"),
                                                       new AntPathRequestMatcher("/entities/*"),
                                                       new AntPathRequestMatcher("/entities/**"),
                                                       new AntPathRequestMatcher("/favicon.ico"),
                                                       new AntPathRequestMatcher("/assets/**/*.png"),
                                                       new AntPathRequestMatcher("/static/**/*"),
                                                       new AntPathRequestMatcher("/**/*.css")).and().httpFirewall(firewall);
    }
}