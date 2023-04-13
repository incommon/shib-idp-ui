package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.CustomPropertiesConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.EntitiesVersioningConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.JsonSchemaComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConverterConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverValidationConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.PlaceholderResolverComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.validator.MetadataResolverValidationService
import edu.internet2.tier.shibboleth.admin.ui.jsonschema.JsonSchemaResourceLocationRegistry
import edu.internet2.tier.shibboleth.admin.ui.jsonschema.JsonSchemaValidationFailedException
import edu.internet2.tier.shibboleth.admin.ui.jsonschema.MetadataResolversSchemaValidatingControllerAdvice
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolversPositionOrderContainerRepository
import edu.internet2.tier.shibboleth.admin.ui.security.model.Group
import edu.internet2.tier.shibboleth.admin.ui.security.model.Role
import edu.internet2.tier.shibboleth.admin.ui.security.model.User
import edu.internet2.tier.shibboleth.admin.ui.security.service.GroupServiceForTesting
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService
import edu.internet2.tier.shibboleth.admin.ui.service.DefaultMetadataResolversPositionOrderContainerService
import edu.internet2.tier.shibboleth.admin.ui.service.IndexWriterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverConverterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolversPositionOrderContainerService
import edu.internet2.tier.shibboleth.admin.ui.util.TestObjectGenerator
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import edu.internet2.tier.shibboleth.admin.util.AttributeUtility
import jakarta.servlet.ServletException
import org.opensaml.saml.metadata.resolver.MetadataResolver
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional

import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ContextConfiguration(classes=[MetadataResolverValidationConfiguration, MetadataResolverConverterConfiguration,
                               MetadataResolverConfiguration, EntitiesVersioningConfiguration, MRCSVILocalConfig,
                               edu.internet2.tier.shibboleth.admin.ui.configuration.TestConfiguration,
                               JsonSchemaComponentsConfiguration.class, PlaceholderResolverComponentsConfiguration])
class MetadataResolverControllerSchemaValidationIntegrationTests extends AbstractBaseDataJpaTest {
    @Autowired
    AttributeUtility attributeUtility

    @Autowired
    MetadataResolversController controller

    @Autowired
    CustomPropertiesConfiguration customPropertiesConfiguration

    @Autowired
    GroupServiceForTesting groupService

    @Autowired
    ObjectMapper mapper

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    @Autowired
    MetadataResolversSchemaValidatingControllerAdvice controllerAdvice

    @Autowired
    UserService userService

    TestObjectGenerator generator
    MockMvc mockMvc

    static String BASE_URI = '/api/MetadataResolvers'

    @Transactional
    def setup() {
        Group gb = new Group()
        gb.setResourceId("testingGroupBBB")
        gb.setName("Group BBB")
        gb.setValidationRegex("^(?:https?:\\/\\/)?(?:[^.]+\\.)?shib\\.org(\\/.*)?\$")
        gb = groupService.createGroup(gb)

        Optional<Role> userRole = roleRepository.findByName("ROLE_USER")
        User user = new User(username: "someUser", roles:[userRole.get()], password: "foo")
        user.setGroup(gb)
        userService.save(user)

        generator = new TestObjectGenerator(attributeUtility, customPropertiesConfiguration)
        metadataResolverRepository.deleteAll()

        mockMvc = MockMvcBuilders.standaloneSetup(controller).setMessageConverters(new MappingJackson2HttpMessageConverter(mapper)).setControllerAdvice(controllerAdvice).build()
    }

    def cleanup() {
        groupService.clearAllForTesting()
        metadataResolverRepository.deleteAll()
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    def 'POST for LocalDynamicMetadataResolver (no validator type) should fail schema validation'() {
        given:
        def jsonBody = """
            {
                "createdDate" : null,
                "modifiedDate" : null,
                "createdBy" : null,
                "modifiedBy" : null,
                "name" : null,
                "requireValidMetadata" : true,
                "failFastInitialization" : true,
                "sortKey" : null,
                "criterionPredicateRegistryRef" : null,
                "useDefaultPredicateRegistry" : true,
                "satisfyAnyPredicates" : false,
                "metadataFilters" : [ {
                    "createdDate" : null,
                    "modifiedDate" : null,
                    "createdBy" : null,
                    "modifiedBy" : null,
                    "name" : "EntityAttributes",
                    "filterEnabled" : false,
                    "version" : 463855403,
                    "entityAttributesFilterTarget" : {
                        "createdDate" : null,
                        "modifiedDate" : null,
                        "createdBy" : null,
                        "modifiedBy" : null,
                        "entityAttributesFilterTargetType" : "ENTITY",
                        "value" : [ "CedewbJJET" ],
                        "audId" : null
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
                    "audId" : null,
                    "@type" : "EntityAttributes"
                }, {
                    "createdDate" : null,
                    "modifiedDate" : null,
                    "createdBy" : null,
                    "modifiedBy" : null,
                    "name" : "EntityRoleWhiteList",
                    "filterEnabled" : false,
                    "version" : 0,
                    "removeRolelessEntityDescriptors" : true,
                    "removeEmptyEntitiesDescriptors" : true,
                    "retainedRoles" : [ "role1", "role2" ],
                    "audId" : null,
                    "@type" : "EntityRoleWhiteList"
                } ],
                "version" : 0,
                "sourceDirectory" : "dir",
                "sourceManagerRef" : null,
                "sourceKeyGeneratorRef" : null,
                "audId" : null,
                "@type" : "LocalDynamicMetadataResolver"
            }
        """

        expect:
        try {
            mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody))
            false
        }
        catch (ServletException expected){
            expected.getCause() instanceof JsonSchemaValidationFailedException
        }
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    def 'POST for DynamicHttpMetadataResolver with invalid payload according to validation'() {
        when:
        def jsonBody = """
            {
                "name" : null,
                "xmlId": "123",
                "metadataURL": "http://metadata",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "DynamicHttpMetadataResolver"
            }
        """

        then:
        try {
            mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody))
            false
        }
        catch (ServletException expected){
            expected.getCause() instanceof JsonSchemaValidationFailedException
        }
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    def 'POST for ResourceBackedMetadataResolver with invalid payload according to validation'() {
        // Require one of: classpathMetadataResource or svnMetadataResource but not both
        when:
        def jsonBody = """
            {
                "name" : null,
                "xmlId": "123",
                "classpathMetadataResource": "/foo",
                "svnMetadataResource": "http://metadata",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "ResourceBackedMetadataResolver"
            }
        """

        def result = mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody))

        then:
        result.andExpect(status().isBadRequest())

        when:
        def jsonBody2 = """
            {
                "name" : null,
                "xmlId": "123",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "ResourceBackedMetadataResolver"
            }
        """

        def result2 = mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody2))

        then:
        result2.andExpect(status().isBadRequest())

        when: 'bad metadata url'
        def jsonBody3 = """
            {
                "name" : null,
                "xmlId": "123",
                "svnMetadataResource": "http://metadata",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "ResourceBackedMetadataResolver"
            }
        """

        def result3 = mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody3))

        then:
        result3.andExpect(status().isBadRequest())

        when:
        def jsonBody4 = """
            {
                "name" : "foo",
                "xmlId": "123",
                "classpathMetadataResource": "http://metadata",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "ResourceBackedMetadataResolver"
            }
        """

        def result4 = mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody4))

        then:
        result4.andExpect(status().isCreated())
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    def 'POST for FileBackedHttpMetadataResolver with invalid payload according to validation'() {
        when:
        def jsonBody = """
            {
                "name" : null,
                "xmlId": "123",
                "metadataURL": "http://metadata",
                "metadataRequestURLConstructionScheme": {"@type": "MetadataQueryProtocol", "content": "scheme"},
                "@type" : "FileBackedHttpMetadataResolver"
            }
        """

        def result = mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody))

        then:
        result.andExpect(status().isBadRequest())
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    def 'POST for FilesystemMetadataResolver (no validator type) should fail schema validation'() {
        given:
        def jsonBody = """
            {
                "name" : null,
                "xmlId": "123",
                "metadataFile": "%{shib.home}/metadata.xml",
                "@type" : "FilesystemMetadataResolver"
            }
        """

        expect:
        try {
            mockMvc.perform(post(BASE_URI).contentType(APPLICATION_JSON).content(jsonBody))
            false
        }
        catch (ServletException expected){
            expected.getCause() instanceof JsonSchemaValidationFailedException
        }
    }

    @TestConfiguration
    private static class MRCSVILocalConfig {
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
        MetadataResolversPositionOrderContainerService metadataResolversPositionOrderContainerService(MetadataResolversPositionOrderContainerRepository positionOrderContainerRepository,
                                                                                                      MetadataResolverRepository resolverRepository) {
            return new DefaultMetadataResolversPositionOrderContainerService(positionOrderContainerRepository, resolverRepository)
        }

        @Bean
        MetadataResolversSchemaValidatingControllerAdvice controllerAdvice(JsonSchemaResourceLocationRegistry jsonSchemaResourceLocationRegistry) {
            MetadataResolversSchemaValidatingControllerAdvice controllerAdvice = new MetadataResolversSchemaValidatingControllerAdvice()
            controllerAdvice.jsonSchemaResourceLocationRegistry = jsonSchemaResourceLocationRegistry
            return controllerAdvice
        }
    }
}