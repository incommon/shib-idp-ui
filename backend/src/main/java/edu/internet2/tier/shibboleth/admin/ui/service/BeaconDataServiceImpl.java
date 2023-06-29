package edu.internet2.tier.shibboleth.admin.ui.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.internet2.tier.shibboleth.admin.ui.domain.BeaconConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEventType;
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconConfigurationRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconEventRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.EntityDescriptorRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.FilterRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.GroupsRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.repository.RoleRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import edu.internet2.tier.shibboleth.admin.ui.service.beacon.BeaconDetail;
import edu.internet2.tier.shibboleth.admin.ui.service.beacon.ShibuiDetail;
import lombok.SneakyThrows;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BeaconDataServiceImpl implements IBeaconDataService {
    private ObjectMapper mapper;
    private String productName;
    private String tierVersion;
    private String version;
    private String db;

    private EntityDescriptorRepository entityDescriptorRepository;
    private MetadataResolverRepository metadataResolverRepository;
    private FilterRepository filterRepository;
    private GroupsRepository groupsRepository;
    private RoleRepository roleRepository;
    private BeaconConfigurationRepository beaconConfigurationRepository;
    private UserService userService;
    private BeaconEventRepository beaconEventRepository;

    public BeaconDataServiceImpl(String productName, InfoEndpoint info, String tierVersion, EntityDescriptorRepository entityDescriptorRepository,
                                 MetadataResolverRepository metadataResolverRepository, FilterRepository filterRepository, GroupsRepository groupsRepository,
                                 RoleRepository roleRepository, BeaconConfigurationRepository beaconConfigurationRepository, UserService userService,
                                 HealthEndpoint health, BeaconEventRepository beaconEventRepository) {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // skip any null values

        this.productName = productName;
        this.version = info.info().get("build") == null ? "unknown" : ((Map)info.info().get("build")).get("version").toString();
        this.db = StringUtils.substringBetween(health.healthForPath("db").toString(), "database=", ",");

        this.tierVersion = StringUtils.isBlank(tierVersion) ? "NA" : tierVersion;

        this.entityDescriptorRepository = entityDescriptorRepository;
        this.metadataResolverRepository = metadataResolverRepository;
        this.filterRepository = filterRepository;
        this.groupsRepository = groupsRepository;
        this.roleRepository = roleRepository;
        this.beaconConfigurationRepository = beaconConfigurationRepository;
        this.userService = userService;
        this.beaconEventRepository = beaconEventRepository;
    }

    @Override
    @SneakyThrows
    public String getBeaconData() {
        BeaconDetail detail = new BeaconDetail().setTbProduct(productName).setTbProductVersion(version).setTbTIERRelease(tierVersion).setShibui(getShibuiDetailData()).setBeaconEvents(getBeaconEvents());
        return mapper.writeValueAsString(detail);
    }

    private Map<String, Long> getBeaconEvents() {
        List<BeaconEvent> results = beaconEventRepository.getEventsSince(DateUtils.addDays(new Date(), -1));
        Map<String, Long> counts = results.stream().collect(Collectors.groupingBy(e -> e.getEventName(), Collectors.counting()));
        return counts;
    }

    @Override
    public void addBeaconEvent(BeaconEvent event) {
        beaconEventRepository.save(event);
    }

    @Override
    public void addEntityDescEnabledEvent() {
        addBeaconEvent(new BeaconEvent(BeaconEventType.METADATA_SOURCE_ENABLED));
    }

    private ShibuiDetail getShibuiDetailData() {
        BeaconConfiguration configuration = beaconConfigurationRepository.getReferenceById(1);

        ShibuiDetail detail = ShibuiDetail.builder()
                                .installationID(configuration.getInstallationId())
                                .authMechanisms(Arrays.asList(BeaconConfiguration.getAuthMechanisms().split(",")))
                                .numberOfMetadataSources(entityDescriptorRepository.getActiveEntityCount())
                                .numberOfMetadataProviders(metadataResolverRepository.getActiveMetadataProviderCount())
                                .numberOfFilters(filterRepository.getActiveFilterCount())
                                .dailyLogins(userService.getDailyLoginCount())
                                .dailyUniqueUserLogins(userService.getDailyUniqueUserLogins())
                                .numberOfGroups((int) groupsRepository.count())
                                .numberOfRoles((int) roleRepository.count())
                                .db(this.db)
                                .build();
        return detail;
    }
}