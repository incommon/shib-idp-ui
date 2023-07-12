package edu.internet2.tier.shibboleth.admin.ui.controller

import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.DynamicHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.FileBackedHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.test.context.ActiveProfiles
import spock.lang.Specification

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["management.endpoints.web.exposure.include=info, health", "shibui.beacon.productName=shibuiProdName", "shibui.beacon.cron=0 3 3 * * ?"])
@Import([LocalConfig.class])
@ActiveProfiles(["no-auth", "dev"])
class MetadataFiltersControllerSchemaValidationIntegrationTests extends Specification {

    @Autowired
    private TestRestTemplate restTemplate

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    static RESOURCE_URI = '/api/MetadataResolvers/%s/Filters'

    private HTTP_POST = { body, resourceId ->
        this.restTemplate.postForEntity(resourceUriFor(RESOURCE_URI, resourceId), createRequestHttpEntityFor(body), Map)
    }

    private static checkJsonValidationIsPerformed = {
        assert it.statusCodeValue == 400
        assert it.body.errorMessage.count('Type mistmatch for null') > 0
        assert it.body.errorMessage.count('Type mistmatch for "not-a-boolean"') > 0
        true
    }

    def 'POST for EntityAttributesFilter with invalid payload according to schema validation'() {
        given:
        def resolver = metadataResolverRepository.save(new DynamicHttpMetadataResolver(name: 'dmr'))
        def postedJsonBody = """            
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

        when:
        def result = HTTP_POST(postedJsonBody, resolver.resourceId)

        then:
        checkJsonValidationIsPerformed(result)

    }

    def 'POST for NameIdFormatFilter with invalid payload according to schema validation'() {
        given:
        def resolver = metadataResolverRepository.save(new FileBackedHttpMetadataResolver(name: 'fbmr', backingFile: '/tmp/metadata.xml'))
        def postedJsonBody = """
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

        when:
        def result = HTTP_POST(postedJsonBody, resolver.resourceId)

        then:
        checkJsonValidationIsPerformed(result)
    }

    private static HttpEntity<String> createRequestHttpEntityFor(String jsonBody) {
        new HttpEntity<String>(jsonBody, ['Content-Type': 'application/json'] as HttpHeaders)
    }

    private static resourceUriFor(String uriTemplate, String resourceId) {
        String.format(uriTemplate, resourceId)
    }

    @org.springframework.boot.test.context.TestConfiguration
    private static class LocalConfig {
        @Bean
        public String getBeaconCronValue() {
            return "0 3 3 * * ?";
        }
    }
}