package edu.internet2.tier.shibboleth.admin.ui.configuration;

import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.security.DefaultAuditorAware;
import edu.internet2.tier.shibboleth.admin.ui.security.model.Role;
import edu.internet2.tier.shibboleth.admin.ui.security.model.User;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.RoleRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.UserRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import edu.internet2.tier.shibboleth.admin.ui.security.springsecurity.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.firewall.DefaultHttpFirewall;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Collections;

/**
 * PREVIOUSLY: Web security configuration. Based on changes from: https://spring.io/blog/2022/02/21/spring-security-without-the-websecurityconfigureradapter
 */
@Configuration
@EnableWebSecurity
@ConditionalOnProperty(name = "shibui.pac4j-enabled", havingValue = "false")
public class SpringSecurityConfig {
    @Value("${shibui.roles.authenticated}")
    private String[] acceptedAuthenticationRoles;

    @Value("${shibui.default-password:}")
    private String defaultPassword;

    @Value("${shibui.logout-url:/dashboard}")
    private String logoutUrl;

    @Autowired
    private RoleRepository roleRepository;

    @Value("${shibui.default-rootuser:root}")
    private String rootUser;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public SpringSecurityConfig() {
        BeaconConfiguration.setAuthMechanisms("default");
    }

    private UserDetailsService adminUserService() {
        if (defaultPassword != null && !"".equals(defaultPassword)) {
            User adminUser = userRepository.findByUsername(rootUser).orElseGet(() ->{
                User u = new User();
                u.setUsername(rootUser);
                u.setPassword(defaultPassword);
                u.setFirstName("admin");
                u.setLastName("user");
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
                    Role r = new Role();
                    r.setName("ROLE_ADMIN");
                    return roleRepository.saveAndFlush(r);
                });
                u.setRoles(Collections.singleton(adminRole));
                u.setEmailAddress("admin@localhost");
                return userService.save(u);
            });
            adminUser.setPassword(defaultPassword);
            userService.save(adminUser);
        }
        return new AdminUserService(userService);
    }

    @Bean
    @Profile("!no-auth")
    public AuditorAware<String> defaultAuditorAware() {
        return new DefaultAuditorAware();
    }

    @Bean
    @Profile("!no-auth")
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        // By setting the csrfRequestAttributeName to null, the CsrfToken must first be loaded to determine what attribute name to use.
        // This causes the CsrfToken to be loaded on every request, otherwise it is not loaded early enough
        requestHandler.setCsrfRequestAttributeName(null);
        http.csrf().csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse());
        http.csrf((csrf) -> csrf.csrfTokenRequestHandler(requestHandler));
        http
            .authorizeHttpRequests()
            .requestMatchers(new AntPathRequestMatcher("/unsecured/**/*"),
                             new AntPathRequestMatcher("/entities*"),
                             new AntPathRequestMatcher("/entities/*"),
                             new AntPathRequestMatcher("/entities/**"),
                             new AntPathRequestMatcher("/actuator/**"),
                             new AntPathRequestMatcher("/api/beacon/send")).permitAll()
            .anyRequest().hasAnyRole(acceptedAuthenticationRoles)
            .and().exceptionHandling().accessDeniedHandler((request, response, accessDeniedException) -> response.sendRedirect("/unsecured/error.html"))
            .and().authenticationProvider(new SimpleAuthenticationProvider(adminUserService())).formLogin()
            .and().httpBasic()
            .and().logout().logoutRequestMatcher(new AntPathRequestMatcher("/logout")).logoutSuccessUrl(logoutUrl);
        SecurityFilterChain sfc = http.build();
        return sfc;
    }

    @Bean
    @Profile("!no-auth")
    /**
     * If the default password is set (in non no-auth mode) then create the default root user and stuff that into an in-memory authentication scheme
     */
    public InMemoryUserDetailsManager userDetailsManager() {
        PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        if (defaultPassword != null && !"".equals(defaultPassword)) {
            User adminUser = userRepository.findByUsername(rootUser).orElseGet(() ->{
                User u = new User();
                u.setUsername(rootUser);
                u.setPassword(defaultPassword);
                u.setFirstName("admin");
                u.setLastName("user");
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
                    Role r = new Role();
                    r.setName("ROLE_ADMIN");
                    return roleRepository.saveAndFlush(r);
                });
                u.setRoles(Collections.singleton(adminRole));
                u.setEmailAddress("admin@localhost");
                return userService.save(u);
            });
            adminUser.setPassword(defaultPassword);
            userService.save(adminUser);
        }
        UserDetails user = org.springframework.security.core.userdetails.User.builder().username(rootUser).password(defaultPassword).roles("ADMIN").passwordEncoder(passwordEncoder::encode).build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    @Profile("!no-auth")
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(new AntPathRequestMatcher("/unsecured/**/*"),
                        new AntPathRequestMatcher("/entities*"),
                        new AntPathRequestMatcher("/entities/*"),
                        new AntPathRequestMatcher("/entities/**"),
                        new AntPathRequestMatcher("/favicon.ico"),
                        new AntPathRequestMatcher("/assets/**/*.png"),
                        new AntPathRequestMatcher("/static/**/*"),
                        new AntPathRequestMatcher("/**/*.css")).and().httpFirewall(allowUrlEncodedSlashHttpFirewall());
    }

    private HttpFirewall allowUrlEncodedSlashHttpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        firewall.setAllowUrlEncodedDoubleSlash(true);
        firewall.setAllowSemicolon(true);
        return firewall;
    }

    @Bean
    @Profile("no-auth")
    public SecurityFilterChain noAuthFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable();
        http.headers().frameOptions().disable();
        return http.build();
    }

    @Bean
    @Profile("!no-auth")
    public WebSecurityCustomizer noAuthWebSecurityCustomizer() {
        return (web) -> web.httpFirewall(defaultFirewall());
    }

    private HttpFirewall defaultFirewall() {
        DefaultHttpFirewall defaultFirewall = new DefaultHttpFirewall();
        defaultFirewall.setAllowUrlEncodedSlash(true);
        return defaultFirewall;
    }

    class SimpleAuthenticationProvider implements AuthenticationProvider {
        private PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        private UserDetailsService service;

        public SimpleAuthenticationProvider(UserDetailsService service){
            this.service = service;
        }

        @Override
        public Authentication authenticate(Authentication authentication) throws AuthenticationException {
            // if not found, a UsernameNotFoundException is thrown
            UserDetails userDetails = service.loadUserByUsername(authentication.getPrincipal().toString());

            boolean passMatch = passwordEncoder.matches(authentication.getCredentials().toString(), userDetails.getPassword());
            if (!passMatch) {
                throw new BadCredentialsException("Credentials not accepted, please correct and retry");
            }
            return new UsernamePasswordAuthenticationToken(userDetails.getUsername(), userDetails.getPassword(), userDetails.getAuthorities());
        }

        @Override
        public boolean supports(Class<? extends Object> authentication) {
            return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));
        }
    }
}