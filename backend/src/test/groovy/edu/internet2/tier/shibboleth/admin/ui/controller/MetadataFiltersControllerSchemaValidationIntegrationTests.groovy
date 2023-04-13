package edu.internet2.tier.shibboleth.admin.ui.controller

import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.EntitiesVersioningConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverValidationConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.PlaceholderResolverComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.TestMetadataResolverControllerConfiguration
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.DynamicHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.FileBackedHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.opensaml.OpenSamlChainingMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.repository.FilterRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import groovy.json.JsonSlurper
import org.opensaml.saml.metadata.resolver.MetadataResolver
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Profile
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.EnableTransactionManagement
import spock.lang.Specification
import spock.lang.Subject

import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.hamcrest.CoreMatchers.*

@Import([PlaceholderResolverComponentsConfiguration.class, EntitiesVersioningConfiguration.class, TestMetadataResolverControllerConfiguration.class,
        MetadataResolverValidationConfiguration.class, MFCILocalConfig.class])
@ActiveProfiles(["no-auth", "dev", "mfcsvi-test"])
class MetadataFiltersControllerSchemaValidationIntegrationTests extends AbstractBaseDataJpaTest {
    @Subject
    @Autowired
    def MetadataFiltersController controller

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    def mockMvcMetaResolverFilterController
    JsonSlurper jsonSlurper = new JsonSlurper()
    static BASE_URI = '/api/MetadataResolvers'

    def setup() {
        mockMvcMetaResolverFilterController = MockMvcBuilders.standaloneSetup(controller).build()
    }

    def 'POST for EntityAttributesFilter with invalid payload according to schema validation'() {
        given:
        def resolver = metadataResolverRepository.save(new DynamicHttpMetadataResolver(name: 'dmr'))
        def resolverResourceId = resolver.resourceId
        def jsonBody = """
            {
                    "name" : "EntityAttributes",
                    "filterEnabled" : "not-a-boolean",
                    "entityAttributesFilterTarget" : {
                        "entityAttributesFilterTargetType" : "ENTITY",
                        "value" : [ "CedewbJJET" ]
                    },
                    "attributeRelease" : [ "9ktPyjjiCn" ],
                    "relyingPartyOverrides" : {
                        "signAssertion" : false,
                        "dontSignResponse" : true,
                        "turnOffEncryption" : true,
                        "useSha" : false,
                        "ignoreAuthenticationMethod" : false,
                        "omitNotBefore" : true,
                        "responderId" : null,
                        "nameIdFormats" : [ ],
                        "authenticationMethods" : [ ]
                    },
                    "@type" : "EntityAttributes"
            }
        """

        expect:
        def result = mockMvcMetaResolverFilterController.perform(post("$BASE_URI/$resolverResourceId/Filters").contentType(APPLICATION_JSON).content(jsonBody))
        result.andExpect(status().isBadRequest())
        result.andReturn().resolvedException instanceof HttpMessageNotReadableException
        result.andReturn().resolvedException.getMessage().contains("not-a-boolean")
    }

    @WithMockAdmin
    def 'POST for NameIdFormatFilter with invalid payload according to schema validation'() {
        given:
        def resolver = metadataResolverRepository.save(new FileBackedHttpMetadataResolver(name: 'fbmr', backingFile: '/tmp/metadata.xml'))
        def resolverResourceId = resolver.resourceId
        def jsonBody = """
            {
              "name" : null,
              "filterEnabled" : "not-a-boolean",
              "removeExistingFormats" : false,
              "formats" : [ "urn:oasis:names:tc:SAML:2.0:nameid-format:persistent" ],
              "nameIdFormatFilterTarget" : {
                "nameIdFormatFilterTargetType" : "ENTITY",
                "value" : [ "https://sp1.example.org" ]
              },
              "@type" : "NameIDFormat"
            }"""

        expect:
        def result = mockMvcMetaResolverFilterController.perform(post("$BASE_URI/$resolverResourceId/Filters").contentType(APPLICATION_JSON).content(jsonBody))
        result.andExpect(status().isBadRequest())
        result.andReturn().resolvedException instanceof HttpMessageNotReadableException
        result.andReturn().resolvedException.getMessage().contains("not-a-boolean")
    }

    @TestConfiguration
    @Profile("mfcsvi-test")
    @EnableTransactionManagement
    static class MFCILocalConfig {
        @Bean
        MetadataResolver metadataResolver() {
            new OpenSamlChainingMetadataResolver().with {
                it.id = 'tester'
                it.initialize()
                return it
            }
        }

        @Bean
        MetadataFiltersController metadataFiltersController(MetadataResolver chainingMetadataResolver,
                                                            FilterRepository filterRepository,
                                                            IGroupService groupService,
                                                            MetadataResolverService metadataResolverService,
                                                            MetadataResolverRepository metadataResolverRepository,
                                                            UserService userService) {
            MetadataFiltersController controller = new MetadataFiltersController()
            controller.chainingMetadataResolver = chainingMetadataResolver
            controller.filterRepository = filterRepository
            controller.groupService = groupService
            controller.metadataResolverService = metadataResolverService
            controller.repository = metadataResolverRepository
            controller.userService = userService
            return controller
        }
    }
}