package edu.internet2.tier.shibboleth.admin.ui.configuration;

import com.fasterxml.jackson.databind.Module;
import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.opensaml.OpenSamlObjects;
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconConfigurationRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconEventRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.EntityDescriptorRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.FilterRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolversPositionOrderContainerRepository;
import edu.internet2.tier.shibboleth.admin.ui.scheduled.EntityDescriptorFilesScheduledTasks;
import edu.internet2.tier.shibboleth.admin.ui.scheduled.ExternalMetadataProvidersScheduledTasks;
import edu.internet2.tier.shibboleth.admin.ui.scheduled.MetadataProvidersScheduledTasks;
import edu.internet2.tier.shibboleth.admin.ui.security.model.listener.GroupUpdatedEntityListener;
import edu.internet2.tier.shibboleth.admin.ui.security.model.listener.UserUpdatedEntityListener;
import edu.internet2.tier.shibboleth.admin.ui.security.permission.IShibUiPermissionEvaluator;
import edu.internet2.tier.shibboleth.admin.ui.security.permission.ShibUiPermissionDelegate;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.DynamicRegistrationInfoRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.GroupsRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.OwnershipRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.RoleRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.UserRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import edu.internet2.tier.shibboleth.admin.ui.service.BeaconDataServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.DefaultMetadataResolversPositionOrderContainerService;
import edu.internet2.tier.shibboleth.admin.ui.service.DirectoryService;
import edu.internet2.tier.shibboleth.admin.ui.service.DirectoryServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.DynamicRegistrationService;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityIdsSearchService;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityIdsSearchServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityService;
import edu.internet2.tier.shibboleth.admin.ui.service.FileCheckingFileWritingService;
import edu.internet2.tier.shibboleth.admin.ui.service.FileWritingService;
import edu.internet2.tier.shibboleth.admin.ui.service.FilterTargetService;
import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService;
import edu.internet2.tier.shibboleth.admin.ui.service.JPADynamicRegistrationServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.JPAEntityServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.JPAFilterTargetServiceImpl;
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService;
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolversPositionOrderContainerService;
import edu.internet2.tier.shibboleth.admin.ui.service.ShibRestTemplateDelegate;
import edu.internet2.tier.shibboleth.admin.util.AttributeUtility;
import edu.internet2.tier.shibboleth.admin.util.EntityDescriptorConversionUtils;
import edu.internet2.tier.shibboleth.admin.util.LuceneUtility;
import edu.internet2.tier.shibboleth.admin.util.ModelRepresentationConversions;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import org.apache.lucene.analysis.Analyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.util.UrlPathHelper;

import javax.sql.DataSource;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@SpringBootConfiguration
@Import(SearchConfiguration.class)
@ComponentScan(basePackages = "{ edu.internet2.tier.shibboleth.admin.ui.service }")
@EnableConfigurationProperties({CustomPropertiesConfiguration.class, ShibUIConfiguration.class})
@Slf4j
public class CoreShibUiConfiguration {
    @Bean
    public OpenSamlObjects openSamlObjects() {
        return new OpenSamlObjects();
    }

    @Bean
    public EntityService jpaEntityService() {
        return new JPAEntityServiceImpl(openSamlObjects());
    }

    @Bean
    public FilterTargetService jpaFilterTargetService() {
        return new JPAFilterTargetServiceImpl();
    }

    @Bean
    public AttributeUtility attributeUtility() {
        return new AttributeUtility(openSamlObjects());
    }

    @Autowired
    LocaleResolver localeResolver;

    @Autowired
    ResourceBundleMessageSource messageSource;

    @Bean
    @ConditionalOnProperty(name = "shibui.metadata-dir")
    public EntityDescriptorFilesScheduledTasks entityDescriptorFilesScheduledTasks(EntityDescriptorRepository entityDescriptorRepository, @Value("${shibui.metadata-dir}") final String metadataDir) {
        return new EntityDescriptorFilesScheduledTasks(metadataDir, entityDescriptorRepository, openSamlObjects(), fileWritingService());
    }

    @Bean
    @ConditionalOnProperty(name = "shibui.metadataProviders.target")
    public MetadataProvidersScheduledTasks metadataProvidersScheduledTasks(@Value("${shibui.metadataProviders.target}") final Resource resource, final MetadataResolverService metadataResolverService) {
        return new MetadataProvidersScheduledTasks(resource, metadataResolverService, fileWritingService());
    }

    @Bean
    @ConditionalOnProperty(name = "shibui.external.metadataProviders.target")
    public ExternalMetadataProvidersScheduledTasks externalMetadataProvidersScheduledTasks(@Value("${shibui.external.metadataProviders.target}") final Resource resource, final MetadataResolverService metadataResolverService) {
        return new ExternalMetadataProvidersScheduledTasks(resource, metadataResolverService, fileWritingService());
    }

    @Bean
    public EntityIdsSearchService entityIdsSearchService(LuceneUtility luceneUtility, Analyzer fullTokenAnalyzer) {
        return new EntityIdsSearchServiceImpl(luceneUtility, fullTokenAnalyzer);
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor localeChangeInterceptor = new LocaleChangeInterceptor();
        localeChangeInterceptor.setParamName("lang");
        return localeChangeInterceptor;
    }

    /**
     * A WebMvcConfigurer that won't mangle the path for the entities endpoint.
     *
     * inspired by [
     * https://stackoverflow.com/questions/13482020/encoded-slash-2f-with-spring-requestmapping-path-param-gives-http-400 ]
     *
     * @return configurer
     */
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void configurePathMatch(PathMatchConfigurer configurer) {
                UrlPathHelper helper = new UrlPathHelper() {
                    @Override
                    public String getServletPath(HttpServletRequest request) {
                        String servletPath = getOriginatingServletPath(request);
                        if (servletPath.startsWith("/api/entities")) {
                            return servletPath;
                        } else {
                            return super.getOriginatingServletPath(request);
                        }
                    }

                    @Override
                    public String getOriginatingServletPath(HttpServletRequest request) {
                        String servletPath = request.getRequestURI().substring(request.getContextPath().length());
                        if (servletPath.startsWith("/api/entities")) {
                            return servletPath;
                        } else {
                            return super.getOriginatingServletPath(request);
                        }
                    }
                };
                helper.setUrlDecode(false);
                configurer.setUrlPathHelper(helper);
            }

            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(localeChangeInterceptor());
            }
        };
    }

    @Bean
    public MetadataResolversPositionOrderContainerService metadataResolversPositionOrderContainerService(
                    MetadataResolversPositionOrderContainerRepository positionOrderContainerRepository,
                    MetadataResolverRepository resolverRepository) {

        return new DefaultMetadataResolversPositionOrderContainerService(positionOrderContainerRepository, resolverRepository);

    }

    @Bean
    public DirectoryService directoryService(@Value("${shibui.lucene.dir}") final String path) {
        return new DirectoryServiceImpl(path);
    }

    @Bean
    public LuceneUtility luceneUtility(DirectoryService directoryService) {
        return new LuceneUtility(directoryService);
    }

    @Bean
    public CustomPropertiesConfiguration customPropertiesConfiguration() {
        return new CustomPropertiesConfiguration();
    }

    @Bean
    public Module stringTrimModule() {
        return new StringTrimModule();
    }

    @Bean
    public ModelRepresentationConversions modelRepresentationConversions() {
        return new ModelRepresentationConversions(customPropertiesConfiguration());
    }

    @Bean
    public UserService userService(IGroupService groupService, OwnershipRepository ownershipRepository, RoleRepository roleRepository, UserRepository userRepository) {
        return new UserService(groupService, ownershipRepository, roleRepository, userRepository);
    }

    @Bean
    public FileWritingService fileWritingService() {
        return new FileCheckingFileWritingService();
    }

    @Bean
    public EntityDescriptorConversionUtils EntityDescriptorConverstionUtilsInit(EntityService entityService, OpenSamlObjects oso) {
        EntityDescriptorConversionUtils.setEntityService(entityService);
        EntityDescriptorConversionUtils.setOpenSamlObjects(oso);
        return new EntityDescriptorConversionUtils();
    }

    @Bean
    public GroupUpdatedEntityListener groupUpdatedEntityListener(OwnershipRepository repo, GroupsRepository groupsRepository) {
        GroupUpdatedEntityListener listener = new GroupUpdatedEntityListener();
        listener.init(repo, groupsRepository);
        return listener;
    }

    @Bean
    public UserUpdatedEntityListener userUpdatedEntityListener(OwnershipRepository repo, GroupsRepository groupRepo) {
        UserUpdatedEntityListener listener = new UserUpdatedEntityListener();
        listener.init(repo, groupRepo);
        return listener;
    }

    @Bean
    public IShibUiPermissionEvaluator shibUiPermissionEvaluator(EntityDescriptorRepository entityDescriptorRepository, UserService userService, DynamicRegistrationInfoRepository driRepo) {
        // TODO: @jj define type to return for Grouper integration
        return new ShibUiPermissionDelegate(driRepo, entityDescriptorRepository, userService);
    }

    @Bean
    public DynamicRegistrationService dynamicRegistrationService(DynamicRegistrationInfoRepository driRepo, OwnershipRepository ownershipRepo,
                    IShibUiPermissionEvaluator permissionEvaluator, UserService userService, IGroupService groupService,
                    @Qualifier("shibUIConfiguration") ShibUIConfiguration config, RestTemplateBuilder restTemplateBuilder) {
        ShibRestTemplateDelegate delegate = new ShibRestTemplateDelegate(config);
        return new JPADynamicRegistrationServiceImpl(groupService, driRepo, ownershipRepo, delegate, permissionEvaluator, userService);
    }

    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder().withJdbcTemplate(new JdbcTemplate(dataSource)).usingDbTime().build());
    }

    @Bean
    public String getBeaconCronValue(BeaconConfigurationRepository repo, @Value("${shibui.beacon.send.cron:nodefault}") String valueFromConfig)
    {
        Optional<BeaconConfiguration> obc = repo.findById(1);
        BeaconConfiguration bc;
        if (obc.isEmpty()) {
            //set random cron in db
            BeaconConfiguration newbc = new BeaconConfiguration();
            Random rand = new Random();
            String cron = "0 " + rand.nextInt(60) + " " + rand.nextInt(4) + " * * ?";
            if (valueFromConfig.endsWith("?")) {
                cron = valueFromConfig;
            }
            newbc.setSendCron(cron);
            try {
                repo.save(newbc);
            }
            catch(Exception e) {
                log.debug("Error trying to create new BEACON CRON - should be ok");
            }
            bc = repo.findById(1).get();
        } else {
            bc = obc.get();
        }
        log.info("Scheduling beacon cron: {}", bc.getSendCron());
        return bc.getSendCron();
    }

    @Bean
    public IBeaconDataService getBeaconDataService(@Value("${shibui.beacon.productName:ShibUi}") String productName, InfoEndpoint info, @Value("#{environment.TIERVERSION}") String tierVersion,
                                                   EntityDescriptorRepository entityDescriptorRepository, MetadataResolverRepository metadataResolverRepository, FilterRepository filterRepository,
                                                   GroupsRepository groupsRepository, RoleRepository roleRepository, BeaconConfigurationRepository beaconConfigurationRepository,
                                                   UserService userService, HealthEndpoint healthEndpoint, BeaconEventRepository beaconEventRepository) {
        BeaconDataServiceImpl result = new BeaconDataServiceImpl(productName, info, tierVersion, entityDescriptorRepository, metadataResolverRepository, filterRepository, groupsRepository, roleRepository, beaconConfigurationRepository, userService, healthEndpoint, beaconEventRepository);
        return result;
    }

    @Bean
    public List<URL> beaconEndpointUrl(@Value("${shibui.beacon.url}") String urls) throws MalformedURLException {
        List<URL> result = new ArrayList<>();
        for (String url : Arrays.asList(urls.split(","))) {
            result.add(new URL(url));
        }
        return result;
    }

    @Bean
    public AuthenticationEventPublisher authenticationEventPublisher(ApplicationEventPublisher applicationEventPublisher, UserService userService) {
        return new RecordLoginHandler(applicationEventPublisher, userService);
    }

    class RecordLoginHandler extends DefaultAuthenticationEventPublisher {
        private UserService userService;

        public RecordLoginHandler(ApplicationEventPublisher applicationEventPublisher, UserService userService) {
            super(applicationEventPublisher);
            this.userService = userService;
        }

        @Override
        public void publishAuthenticationSuccess(Authentication authentication) {
            super.publishAuthenticationSuccess(authentication);
            userService.updateLoginRecord(authentication.getName());
        }
    }
}