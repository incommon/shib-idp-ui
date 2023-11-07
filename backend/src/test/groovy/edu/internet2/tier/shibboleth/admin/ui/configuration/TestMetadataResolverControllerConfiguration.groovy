package edu.internet2.tier.shibboleth.admin.ui.configuration

import edu.internet2.tier.shibboleth.admin.ui.controller.MetadataResolversController
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.validator.MetadataResolverValidationService
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolversPositionOrderContainerRepository
import edu.internet2.tier.shibboleth.admin.ui.service.DefaultMetadataResolversPositionOrderContainerService
import edu.internet2.tier.shibboleth.admin.ui.service.IndexWriterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverConverterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolversPositionOrderContainerService
import org.opensaml.saml.metadata.resolver.MetadataResolver
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
public class TestMetadataResolverControllerConfiguration {
    @Bean
    MetadataResolversController metadataResolversController(MetadataResolverRepository metadataResolverRepository, MetadataResolverValidationService metadataResolverValidationService,
                    MetadataResolverService metadataResolverService, MetadataResolversPositionOrderContainerService positionOrderContainerService,
                    IndexWriterService indexWriterService, MetadataResolver chainingMetadataResolver,
                    MetadataResolverConverterService metadataResolverConverterService, MetadataResolverVersionService versionService) {
        MetadataResolversController mrc = new MetadataResolversController().with {
            it.resolverRepository = metadataResolverRepository
            it.metadataResolverValidationService = metadataResolverValidationService
            it.metadataResolverService = metadataResolverService
            it.positionOrderContainerService = positionOrderContainerService
            it.indexWriterService = indexWriterService
            it.chainingMetadataResolver = chainingMetadataResolver
            it.metadataResolverConverterService = metadataResolverConverterService
            it.versionService = versionService
            it
        }
        return mrc
    }

    @Bean
    MetadataResolversPositionOrderContainerService metadataResolversPositionOrderContainerService(
                    MetadataResolversPositionOrderContainerRepository positionOrderContainerRepository,
                    MetadataResolverRepository resolverRepository) {
        return new DefaultMetadataResolversPositionOrderContainerService(positionOrderContainerRepository, resolverRepository)
    }
}