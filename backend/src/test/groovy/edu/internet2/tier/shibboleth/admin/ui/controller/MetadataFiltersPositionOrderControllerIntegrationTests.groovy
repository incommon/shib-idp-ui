package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.EntitiesVersioningConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConverterConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverValidationConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.TestMetadataResolverControllerConfiguration
import edu.internet2.tier.shibboleth.admin.ui.controller.support.RestControllersSupport
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.util.TestObjectGenerator
import edu.internet2.tier.shibboleth.admin.util.AttributeUtility
import jakarta.servlet.ServletException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.client.HttpClientErrorException
import spock.lang.Subject

import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@Import([MetadataResolverConfiguration.class, MetadataResolverValidationConfiguration.class, MetadataResolverConverterConfiguration.class,
         EntitiesVersioningConfiguration.class, edu.internet2.tier.shibboleth.admin.ui.configuration.TestConfiguration.class, TestMetadataResolverControllerConfiguration.class])
@ActiveProfiles("no-auth")
class MetadataFiltersPositionOrderControllerIntegrationTests extends AbstractBaseDataJpaTest {
    @Autowired
    AttributeUtility attributeUtility

    @Autowired
    ObjectMapper mapper

    @Autowired
    MetadataResolversController metadataResolverController

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    @Autowired
    RestControllersSupport restControllersSupport

    @Subject def metadataFiltersPositionOrderController
    def mockMvcMetaFiltersPositionOrderController
    def mockMvcMetadataResolverController
    TestObjectGenerator generator

    static BASE_URI = '/api/MetadataResolvers'
    static RESOURCE_URI = "$BASE_URI/%s/FiltersPositionOrder"

    def setup() {
        generator = new TestObjectGenerator(attributeUtility)
        metadataFiltersPositionOrderController = new MetadataFiltersPositionOrderController()
        metadataFiltersPositionOrderController.restControllersSupport = restControllersSupport
        metadataFiltersPositionOrderController.metadataResolverRepository = metadataResolverRepository
        mockMvcMetaFiltersPositionOrderController = MockMvcBuilders.standaloneSetup(metadataFiltersPositionOrderController).build()
        mockMvcMetadataResolverController = MockMvcBuilders.standaloneSetup(metadataResolverController).setMessageConverters(new MappingJackson2HttpMessageConverter(mapper)).build()
    }

//    def cleanup() {
//        super.cleanup()
//        metadataResolverRepository.deleteAll()
//    }

    def "GET Filter Position Order for non-existent resolver"() {
        expect:
        try {
            mockMvcMetaFiltersPositionOrderController.perform(get(resourceUriFor('non-existent-resolver-id')))
        }
        catch (Exception e) {
            e instanceof ServletException
            e.getCause() instanceof HttpClientErrorException
            ((HttpClientErrorException)e.getCause()).getStatusCode() == HttpStatus.NOT_FOUND
        }
    }

    def "GET Default Filter Position Order for filters originally attached to a resolver"() {
        given: 'MetadataResolver with 2 filters in data store'
        def resolver = createResolverWithTwoFilters()

        when: 'GET request is made to retrieve position order of filters'
        def result = mockMvcMetaFiltersPositionOrderController.perform(get(resourceUriFor(resolver.resourceId)))

        then: 'Original filters order is preserved'
        result.andExpect(status().isOk())

        result.andExpect(jsonPath("\$[0]").value(resolver.firstFilterResourceId))
              .andExpect(jsonPath("\$[1]").value(resolver.secondFilterResourceId))
    }

    def "Reorder filters and verify the position within resolver persisted accordingly"() {
        given: 'MetadataResolver with 2 filters in data store'
        def resolver = createResolverWithTwoFilters()
        def resolverResourceId = resolver.resourceId
        def reOrderedFiltersPosition = [resolver.secondFilterResourceId, resolver.firstFilterResourceId]

        when: 'POST is made to re-order filters position'
        def jsonBody = mapper.writeValueAsString(reOrderedFiltersPosition)
        def reorderPOSTResult = mockMvcMetaFiltersPositionOrderController.perform(post(resourceUriFor(resolverResourceId)).contentType(APPLICATION_JSON).content(jsonBody))

        then: 'Request completed successfully'
        reorderPOSTResult.andExpect(status().isNoContent())

        and: 'GET request is made to retrieve position order of filters'
        def positionOrderResult = mockMvcMetaFiltersPositionOrderController.perform(get(resourceUriFor(resolverResourceId)))

        then:
        positionOrderResult.andExpect(jsonPath("\$[1]").value(resolver.firstFilterResourceId))
                           .andExpect(jsonPath("\$[0]").value(resolver.secondFilterResourceId))

        and: "Request is made to retrieve the resolver with affected filters"

        def resolverResult = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        resolverResult.andExpect(status().isOk())
        resolverResult.andExpect(jsonPath("\$.metadataFilters[0].resourceId").value(reOrderedFiltersPosition[0]))
                      .andExpect(jsonPath("\$.metadataFilters[1].resourceId").value(reOrderedFiltersPosition[1]))
    }

    def "Reorder filters with bad data"() {
        given: 'MetadataResolver with 2 filters in data store'
        def resolver = createResolverWithTwoFilters()
        def resolverResourceId = resolver.resourceId
        def originalFiltersPosition = [resolver.firstFilterResourceId, resolver.secondFilterResourceId]
        //Only one filter in order position data, while there are two filters
        def reOrderedFiltersPosition = [resolver.secondFilterResourceId]

        when: 'POST is made to re-order filters position with invalid number of filters to re-order'
        def jsonBody = mapper.writeValueAsString(reOrderedFiltersPosition)
        def reorderPOSTResult = mockMvcMetaFiltersPositionOrderController.perform(post(resourceUriFor(resolverResourceId)).contentType(APPLICATION_JSON).content(jsonBody))

        then: 'Request completed successfully with 400'
        reorderPOSTResult.andExpect(status().isBadRequest())

        and: 'GET request is made to retrieve position order of filters'
        def result = mockMvcMetaFiltersPositionOrderController.perform(get(resourceUriFor(resolverResourceId)))

        then: 'Original filters position order is retrieved'
        result.andExpect(status().isOk())
        result.andExpect(jsonPath("\$[0]").value(originalFiltersPosition[0]))
              .andExpect(jsonPath("\$[1]").value(originalFiltersPosition[1]))

        and: "Request is made to retrieve the resolver with original filters"
        def resolverResult = mockMvcMetadataResolverController.perform(get("$BASE_URI/$resolverResourceId"))

        then:
        resolverResult.andExpect(status().isOk())
        resolverResult.andExpect(jsonPath("\$.metadataFilters[0].resourceId").value(originalFiltersPosition[0]))
                      .andExpect(jsonPath("\$.metadataFilters[1].resourceId").value(originalFiltersPosition[1]))

        and: 'POST is made to re-order filters position with invalid resource ids'
        def jsonBody2 = mapper.writeValueAsString([resolver.secondFilterResourceId, 'invalid-id'])
        def reorderPOSTResult_2 = mockMvcMetaFiltersPositionOrderController.perform(post(resourceUriFor(resolverResourceId)).contentType(APPLICATION_JSON).content(jsonBody2))

        then: 'Request completed successfully with 400'
        reorderPOSTResult_2.andExpect(status().isBadRequest())
    }

    private createResolverWithTwoFilters() {
        def resolver = generator.buildRandomMetadataResolverOfType('FileBacked')
        resolver.metadataFilters = [generator.signatureValidationFilter(), generator.entityRoleWhitelistFilter()]
        def resolverResourceId = resolver.resourceId
        def firstFilterResourceId = resolver.metadataFilters[0].resourceId
        def secondFilterResourceId = resolver.metadataFilters[1].resourceId
        metadataResolverRepository.save(resolver)

        [resourceId            : resolverResourceId,
         firstFilterResourceId : firstFilterResourceId,
         secondFilterResourceId: secondFilterResourceId]
    }

    private static resourceUriFor(String resolverResourceId) {
        String.format(RESOURCE_URI, resolverResourceId)
    }
}