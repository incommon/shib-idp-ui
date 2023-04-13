package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.JsonSchemaComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.jsonschema.JsonSchemaResourceLocationRegistry
import edu.internet2.tier.shibboleth.admin.ui.service.JsonSchemaBuilderService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import spock.lang.Subject

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@Import([JsonSchemaComponentsConfiguration.class, MSUIDCIConfig.class])
class GoodJSONMetadataSourcesUiDefinitionControllerIntegrationTests extends AbstractBaseDataJpaTest {
    @Autowired
    @Subject
    MetadataSourcesUiDefinitionController controller

    def mockMvc

    def setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build()
    }

    def "GET Metadata Sources UI definition schema"() {
        when: 'GET request is made for metadata source UI definition schema'
        def result = mockMvc.perform(get('/api/ui/MetadataSources'))

        then: "Request completed successfully"
        result.andExpect(status().isOk())
              .andExpect(jsonPath("\$.properties.entityId.title").value("label.entity-id"))
    }

    @TestConfiguration
    static class MSUIDCIConfig {
        @Bean
        MetadataSourcesUiDefinitionController metadataSourcesUiDefinitionController(JsonSchemaResourceLocationRegistry jsonSchemaResourceLocationRegistry, ObjectMapper jacksonObjectMapper, JsonSchemaBuilderService jsonSchemaBuilderService) {
            MetadataSourcesUiDefinitionController result = new MetadataSourcesUiDefinitionController()
            result.jsonSchemaResourceLocationRegistry = jsonSchemaResourceLocationRegistry
            result.jacksonObjectMapper = jacksonObjectMapper
            result.jsonSchemaBuilderService = jsonSchemaBuilderService
            result.init()
            return result
        }
    }
}