package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.CustomPropertiesConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.EntitiesVersioningConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverValidationConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.PlaceholderResolverComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.TestMetadataResolverControllerConfiguration
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEventType
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilter
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilterTarget
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.opensaml.OpenSamlChainingMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.repository.BeaconEventRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.FilterRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService
import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverConverterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService
import edu.internet2.tier.shibboleth.admin.ui.util.TestObjectGenerator
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import edu.internet2.tier.shibboleth.admin.util.AttributeUtility
import edu.internet2.tier.shibboleth.admin.util.OpenSamlChainingMetadataResolverUtil
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import jakarta.servlet.ServletException
import org.opensaml.saml.metadata.resolver.MetadataResolver
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Profile
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.EnableTransactionManagement
import spock.lang.Subject

import java.lang.reflect.UndeclaredThrowableException

import static edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilterTarget.EntityAttributesFilterTargetType.CONDITION_SCRIPT
import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@Import([PlaceholderResolverComponentsConfiguration.class, EntitiesVersioningConfiguration.class, TestMetadataResolverControllerConfiguration.class,
         MetadataResolverValidationConfiguration.class, MFCILocalConfig.class])
@ActiveProfiles(["no-auth", "mfci-test"])
class MetadataFiltersControllerIntegrationTests extends AbstractBaseDataJpaTest {
    @Autowired
    AttributeUtility attributeUtility

    @Autowired
    MetadataResolver chainingMetadataResolver

    @Subject
    @Autowired
    def MetadataFiltersController controller

    @Autowired
    CustomPropertiesConfiguration customPropertiesConfiguration

    @Autowired
    TestObjectGenerator generator

    @Autowired
    MetadataResolversController metadataResolverController

    @Autowired
    MetadataResolverConverterService metadataResolverConverterService

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    @Autowired
    private IBeaconDataService beaconDataService

    @Autowired
    private BeaconEventRepository beaconEventRepository

    @Autowired
    ObjectMapper mapper

    JsonSlurper jsonSlurper = new JsonSlurper()
    def mockMvcMetaResolverFilterController
    def mockMvcMetadataResolverController

    static BASE_URI = '/api/MetadataResolvers'

    def setup() {
        mockMvcMetaResolverFilterController = MockMvcBuilders.standaloneSetup(controller).build()
        mockMvcMetadataResolverController = MockMvcBuilders.standaloneSetup(metadataResolverController).setMessageConverters(new MappingJackson2HttpMessageConverter(mapper)).build()
        generator = new TestObjectGenerator(attributeUtility, customPropertiesConfiguration)
        mapper = new ObjectMapper()
        mapper.enable(SerializationFeature.INDENT_OUTPUT)
        mapper.registerModule(new JavaTimeModule())
    }

    def cleanup() {
        metadataResolverRepository.deleteAll()
        beaconEventRepository.deleteAll()
    }

    @WithMockAdmin
    def "PUT EntityAttributesFilter no change"() {
        given: 'MetadataResolver with attached entity attributes is available in data store'
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        resolver.metadataFilters << generator.entityAttributesFilter()
        def filterResourceId = resolver.metadataFilters[0].resourceId
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)
        MetadataResolver openSamlRepresentation = metadataResolverConverterService.convertToOpenSamlRepresentation(resolver)
        OpenSamlChainingMetadataResolverUtil.updateChainingMetadataResolver((OpenSamlChainingMetadataResolver) chainingMetadataResolver, openSamlRepresentation)

        when: 'GET request is made with resource Id matching the existing filter'
        def result = mockMvcMetaResolverFilterController.perform(get("$BASE_URI/$resolverResourceId/Filters/$filterResourceId"))
        def existingFilterMap = jsonSlurper.parseText(getResultBody(result))

        and: 'PUT call is made with unmodified filter state'
        def updatedResultFromPUT = mockMvcMetaResolverFilterController.perform(put("$BASE_URI/$resolverResourceId/Filters/$filterResourceId").contentType(APPLICATION_JSON).content(JsonOutput.toJson(existingFilterMap)))

        then:
        updatedResultFromPUT.andExpect(status().isOk())

        beaconDataService.getBeaconEvents().get(BeaconEventType.METADATA_FILTER_MODIFIED.name()).longValue() == 1
    }

    @WithMockAdmin
    def "PUT EntityAttributesFilter and update it"() {
        given: 'MetadataResolver with attached entity attributes is available in data store'
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        def filter = new EntityAttributesFilter().with {
            it.name = 'SHIBUI-1249'
            it.resourceId = 'SHIBUI-1249'
            it.entityAttributesFilterTarget = new EntityAttributesFilterTarget().with {
                it.entityAttributesFilterTargetType = CONDITION_SCRIPT
                it.singleValue = """
                    echo('notinvalid');
                """
                it
            }
            it
        }
        resolver.metadataFilters << filter
        def filterResourceId = filter.resourceId
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)
        MetadataResolver openSamlRepresentation = metadataResolverConverterService.convertToOpenSamlRepresentation(resolver)
        OpenSamlChainingMetadataResolverUtil.updateChainingMetadataResolver((OpenSamlChainingMetadataResolver) chainingMetadataResolver, openSamlRepresentation)

        when: 'GET request is made with resource Id matching the existing filter'
        def result = mockMvcMetaResolverFilterController.perform(get("$BASE_URI/$resolverResourceId/Filters/$filterResourceId"))

        then:
        result.andExpect(status().isOk())

        when: 'PUT call is made with modified filter state'
        def existingFilterMap = jsonSlurper.parseText(getResultBody(result))
        existingFilterMap.name = 'Entity Attributes Filter Updated'
        def updatedResultFromPUT = mockMvcMetaResolverFilterController.perform(put("$BASE_URI/$resolverResourceId/Filters/$filterResourceId").contentType(APPLICATION_JSON).content(JsonOutput.toJson(existingFilterMap)))

        then:
        updatedResultFromPUT.andExpect(status().isOk())

        beaconDataService.getBeaconEvents().get(BeaconEventType.METADATA_FILTER_MODIFIED.name()).longValue() == 1

        when: 'Update the script filter with bad script does not persist'
        def filterToUpdate = jsonSlurper.parseText(getResultBody(updatedResultFromPUT))
        filterToUpdate.singleValue = """
                    echo('invalid;
                """

        then:
        try {
            mockMvcMetaResolverFilterController.perform(put("$BASE_URI/$resolverResourceId/Filters/$filterResourceId").contentType(APPLICATION_JSON).content(JsonOutput.toJson(filterToUpdate)))
        }
        catch (Exception e) {
            e instanceof ServletException
            e.getCause() instanceof UndeclaredThrowableException
            e.getCause().getCause() instanceof ScriptException
        }
    }

    def "DELETE Filter"() {
        given: 'MetadataResolver with attached filter is available in data store'
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        resolver.metadataFilters << generator.entityAttributesFilter()
        def filterResourceId = resolver.metadataFilters[0].resourceId
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)

        when: 'GET request is made with resource Id matching the existing filter'
        def result = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        result.andExpect(status().isOk())

        and: 'DELETE call is made and then GET call is made for the just deleted resource'
        mockMvcMetaResolverFilterController.perform(delete("$BASE_URI/$resolverResourceId/Filters/$filterResourceId"))
        def GETResultAfterDelete = mockMvcMetaResolverFilterController.perform(get("$BASE_URI/$filterResourceId"))

        then: 'The deleted resource is gone'
        GETResultAfterDelete.andExpect(status().isNotFound())
    }

    def "DELETE Filter with resolver having more than TWO filters attached"() {
        given: 'MetadataResolver with 3 attached filters is available in data store'
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        resolver.metadataFilters << generator.entityAttributesFilter()
        def filter_THREE_ResourceId = resolver.metadataFilters[2].resourceId
        def filter_SIX_ResourceId = resolver.metadataFilters[5].resourceId
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)

        when: 'GET resolver to count the original number of filters'
        def originalResolverResult = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        originalResolverResult.andExpect(jsonPath("\$.metadataFilters.length()").value(7))

        when: 'DELETE call is made for one of the filters and then GET call is made for the just deleted filter'
        mockMvcMetaResolverFilterController.perform(delete("$BASE_URI/$resolverResourceId/Filters/$filter_SIX_ResourceId"))
        def GETResultAfterDelete = mockMvcMetadataResolverController.perform(get("$BASE_URI/$filter_SIX_ResourceId"))

        then: 'The deleted resource is gone'
        GETResultAfterDelete.andExpect(status().isNotFound())

        and: 'GET resolver to count modified number of filters'
        def resolverResult_2 = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        resolverResult_2.andExpect(jsonPath("\$.metadataFilters.length()").value(6))

        and: 'DELETE call is made for one of the filters and then GET call is made for the just deleted filter'
        mockMvcMetaResolverFilterController.perform(delete("$BASE_URI/$resolverResourceId/Filters/$filter_THREE_ResourceId"))
        def GETResultAfterDelete_2 = mockMvcMetadataResolverController.perform(get("$BASE_URI/$filter_THREE_ResourceId"))

        then: 'The deleted resource is gone'
        GETResultAfterDelete_2.andExpect(status().isNotFound())

        and: 'GET resolver to count modified number of filters'
        def resolverResult_3 = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        resolverResult_3.andExpect(jsonPath("\$.metadataFilters.length()").value(5))
    }

    @WithMockAdmin
    def "POST new Filter updates resolver's modifiedDate - SHIBUI-1500"() {
        given: 'MetadataResolver with attached entity attributes is available in data store'
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        def filter = generator.entityAttributesFilter()
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)
        MetadataResolver openSamlRepresentation = metadataResolverConverterService.convertToOpenSamlRepresentation(resolver)
        OpenSamlChainingMetadataResolverUtil.updateChainingMetadataResolver((OpenSamlChainingMetadataResolver) chainingMetadataResolver, openSamlRepresentation)

        when: 'Resolver without filter is fetched'
        def result = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))
        String json = result.andReturn().getResponse().getContentAsString()
        def originalModifiedDate = jsonSlurper.parseText(json).modifiedDate
        def jsonBody = mapper.writeValueAsString(filter)

        and: 'POST call is made with new filter'
        def filterResult = mockMvcMetaResolverFilterController.perform(post("$BASE_URI/$resolverResourceId/Filters").contentType(APPLICATION_JSON).content(jsonBody))
        filterResult.andExpect(status().isCreated())

        def afterFilterAddedModifiedDate = jsonSlurper.parseText(filterResult.andReturn().getResponse().getContentAsString()).modifiedDate

        then:
        originalModifiedDate < afterFilterAddedModifiedDate
    }

    def "EntityAttributesFilter with invalid script does not result in persisting that filter"() {
        expect:
        true
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        def resolverResourceId = resolver.resourceId
        metadataResolverRepository.save(resolver)
        MetadataResolver openSamlRepresentation = metadataResolverConverterService.convertToOpenSamlRepresentation(resolver)
        OpenSamlChainingMetadataResolverUtil.updateChainingMetadataResolver((OpenSamlChainingMetadataResolver) chainingMetadataResolver, openSamlRepresentation)
        def filter = new EntityAttributesFilter().with {
            it.name = 'SHIBUI-1249'
            it.resourceId = 'SHIBUI-1249'
            it.entityAttributesFilterTarget = new EntityAttributesFilterTarget().with {
                it.entityAttributesFilterTargetType = CONDITION_SCRIPT
                it.singleValue = """
                    echo('invalid;
                """
                it
            }
            it
        }

        beaconDataService.getBeaconEvents().get(BeaconEventType.METADATA_FILTER_CREATED.name()) == null

        when:
        def jsonBody = mapper.writeValueAsString(filter)

        then:
        try {
            mockMvcMetaResolverFilterController.perform(post("$BASE_URI/$resolverResourceId/Filters").contentType(APPLICATION_JSON).content(jsonBody))
        }
        catch (Exception e) {
            e instanceof ServletException
            e.getCause() instanceof UndeclaredThrowableException
            e.getCause().getCause() instanceof ScriptException

        }

        when:
        def resolverResult = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        resolverResult.andExpect(status().isOk())
        resolverResult.andExpect(jsonPath("\$.metadataFilters").isEmpty())

        beaconDataService.getBeaconEvents().get(BeaconEventType.METADATA_FILTER_CREATED.name()) == null
    }

    @TestConfiguration
    @Profile("mfci-test")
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