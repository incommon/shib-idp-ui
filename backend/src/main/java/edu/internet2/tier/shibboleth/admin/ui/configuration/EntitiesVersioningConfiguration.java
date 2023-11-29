package edu.internet2.tier.shibboleth.admin.ui.configuration;

import edu.internet2.tier.shibboleth.admin.ui.envers.EnversVersionServiceSupport;
import edu.internet2.tier.shibboleth.admin.ui.repository.EntityDescriptorRepository;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityDescriptorService;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityDescriptorVersionService;
import edu.internet2.tier.shibboleth.admin.ui.service.EnversEntityDescriptorVersionService;
import edu.internet2.tier.shibboleth.admin.ui.service.EnversMetadataResolverVersionService;
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverVersionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootConfiguration
public class EntitiesVersioningConfiguration {

    @PersistenceContext
    private EntityManager entityManager;

    @Bean
    public EntityDescriptorVersionService entityDescriptorVersionService(EntityDescriptorService entityDescriptorService, EntityDescriptorRepository repo) {
        return new EnversEntityDescriptorVersionService(enversVersionServiceSupport(repo), entityDescriptorService);
    }

    @Bean
    public MetadataResolverVersionService metadataResolverVersionService(EntityDescriptorRepository repo) {
        return new EnversMetadataResolverVersionService(enversVersionServiceSupport(repo));
    }

    @Bean
    public EnversVersionServiceSupport enversVersionServiceSupport(EntityDescriptorRepository repo) {
        return new EnversVersionServiceSupport(entityManager, repo);
    }
}