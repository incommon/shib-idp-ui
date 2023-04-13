package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.jayway.jsonpath.JsonPath
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.configuration.CustomPropertiesConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.EntitiesVersioningConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverConverterConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.MetadataResolverValidationConfiguration
import edu.internet2.tier.shibboleth.admin.ui.configuration.PlaceholderResolverComponentsConfiguration
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilter
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilterTarget
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.NameIdFormatFilter
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.NameIdFormatFilterTarget
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.DynamicHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.FileBackedHttpMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.LocalDynamicMetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.MetadataQueryProtocolScheme
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.MetadataResolver
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.RegexScheme
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.TemplateScheme
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.validator.MetadataResolverValidationService
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolversPositionOrderContainerRepository
import edu.internet2.tier.shibboleth.admin.ui.service.DefaultMetadataResolversPositionOrderContainerService
import edu.internet2.tier.shibboleth.admin.ui.service.IndexWriterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverConverterService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolversPositionOrderContainerService
import edu.internet2.tier.shibboleth.admin.ui.util.TestObjectGenerator
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import edu.internet2.tier.shibboleth.admin.util.AttributeUtility
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import spock.lang.Unroll

import static edu.internet2.tier.shibboleth.admin.ui.domain.filters.NameIdFormatFilterTarget.NameIdFormatFilterTargetType.ENTITY
import static org.apache.commons.lang3.RandomStringUtils.randomAlphabetic
import static org.hamcrest.Matchers.hasSize
import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ContextConfiguration(classes=[MetadataResolverValidationConfiguration, MetadataResolverConverterConfiguration,
                               MetadataResolverConfiguration, EntitiesVersioningConfiguration,
                               edu.internet2.tier.shibboleth.admin.ui.configuration.TestConfiguration,
                               PlaceholderResolverComponentsConfiguration, MRCVEILocalConfig])
class MetadataResolverControllerVersionEndpointsIntegrationTests extends AbstractBaseDataJpaTest {
    @Autowired
    AttributeUtility attributeUtility

    @Autowired
    CustomPropertiesConfiguration customPropertiesConfiguration

    @Autowired
    ObjectMapper mapper

    @Autowired
    MetadataResolversController controller

    @Autowired
    MetadataResolverRepository metadataResolverRepository

    @Autowired
    private TestEntityManager testEntityManager

//    @Autowired
//    PlatformTransactionManager txMgr
//
//    @Autowired
//    MetadataResolverVersionService metadataResolverVersionService
    TestObjectGenerator generator
    MockMvc mockMvc

    @Transactional
    def setup() {
        generator = new TestObjectGenerator(attributeUtility, customPropertiesConfiguration)

        mapper.enable(SerializationFeature.INDENT_OUTPUT)
        mapper.registerModule(new JavaTimeModule())

        metadataResolverRepository.deleteAll()

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build()
    }

    def "GET /api/MetadataResolvers/{resourceId}/Versions with non-existent resolver"() {
        when:
        def result = mockMvc.perform(get("/api/MetadataResolvers/non-existent-ed-id/Versions"))

        then:
        result.andExpect(status().isNotFound())
    }

    @WithMockAdmin
    @Transactional
    def "GET /api/MetadataResolvers/{resourceId}/Versions with 1 resolver version"() {
        given:
        MetadataResolver mr = new LocalDynamicMetadataResolver(name: 'resolver')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def result = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions"))

        then:
        result.andExpect(status().isOk())
              .andExpect(content().contentType(APPLICATION_JSON))
              .andExpect(jsonPath("\$").isArray())
              .andExpect(jsonPath("\$", hasSize(1)))
              .andExpect(jsonPath("\$.[0].id").exists())
              .andExpect(jsonPath("\$.[0].creator").isEmpty())
              .andExpect(jsonPath("\$.[0].date").exists())
    }

    def "GET /api/MetadataResolvers/{resourceId}/Versions with 2 resolver versions"() {
        given:
        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'resolver')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        //Will create a second version for UPDATE revision
        mr.name = 'resolverUPDATED'
        testEntityManager.getEntityManager().getTransaction().begin()
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def result = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions"))

        then:
        result.andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath("\$").isArray())
                .andExpect(jsonPath("\$", hasSize(2)))

        String resultStr = result.andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")
        def date1 = JsonPath.read(resultStr, "\$.[0].date")
        def date2 = JsonPath.read(resultStr, "\$.[1].date")

        Integer.parseInt(id1) < Integer.parseInt(id2)
        date1 < date2
    }

    def "GET /api/MetadataResolvers/{resourceId}/Versions/{version} for non existent version"() {
        given:
        MetadataResolver mr = new LocalDynamicMetadataResolver(name: 'resolver')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def result = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions/1999"))

        then:
        result.andExpect(status().isNotFound())
    }

    def "GET /api/MetadataResolvers/{resourceId}/Versions/{version} with 2 resolver versions returns correct resolver for specific version"() {
        given:
        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'resolver')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        //Will create a second version for UPDATE revision
        mr.name = 'resolverUPDATED'
        testEntityManager.getEntityManager().getTransaction().begin()
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions")).andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")

        def mrv1 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id1))
        def mrv2 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2))

        then:
        mrv1.andExpect(status().isOk()).andExpect(jsonPath("\$.name").value("resolver"))
        mrv2.andExpect(status().isOk()).andExpect(jsonPath("\$.name").value("resolverUPDATED"))
    }

    def "SHIBUI-2182"() {
        given:
        def mr = new DynamicHttpMetadataResolver().with {
            it.name = 'resolver2'
            it.metadataRequestURLConstructionScheme = new RegexScheme().with {
                it.match = 'This is the match field'
                it.content = 'some content'
                it
            }
            it
        }
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        //Will create a second version for UPDATE revision
        mr.name = 'resolverUPDATED'
        mr.metadataRequestURLConstructionScheme.match = 'This is the match field too'
        testEntityManager.getEntityManager().getTransaction().begin()
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions")).andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")

        def mrv1 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id1))
        def mrv2 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2))

        then:
        mrv1.andExpect(status().isOk())
            .andExpect(jsonPath("\$.name").value("resolver2"))
            .andExpect(jsonPath("\$.metadataRequestURLConstructionScheme.match").value('This is the match field'))
        mrv2.andExpect(status().isOk())
            .andExpect(jsonPath("\$.name").value("resolverUPDATED"))
            .andExpect(jsonPath("\$.metadataRequestURLConstructionScheme.match").value('This is the match field too'))
    }

    def "SHIBUI-1386"() {
        given:
        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'testme')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        // def filterValue = '''{"type":"EntityAttributes","@type":"EntityAttributes","filterEnabled":true,"entityAttributesFilterTarget":{"entityAttributesFilterTargetType":"ENTITY","value":["https://idp.unicon.net/idp/shibboleth"]},"relyingPartyOverrides":{"signAssertion":false,"dontSignResponse":false,"turnOffEncryption":false,"useSha":false,"ignoreAuthenticationMethod":false,"omitNotBefore":false,"nameIdFormats":[],"authenticationMethods":[],"forceAuthn":false},"attributeRelease":[],"name":"Test Filter 1"}'''
        def filter = new EntityAttributesFilter(
                name: 'filtertestme',
                filterEnabled: true
        ).with {
            it.relyingPartyOverrides = [
                    'signAssertion': true
            ]
            it.setEntityAttributesFilterTarget(new EntityAttributesFilterTarget().with {
                it.entityAttributesFilterTargetType = EntityAttributesFilterTarget.EntityAttributesFilterTargetType.ENTITY
                it.value = ['https://testme/sp']
                it
            })
            it
        }
        mr.metadataFilters.add(filter)
        testEntityManager.getEntityManager().getTransaction().begin()
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions")).andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")

        def mrv1 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id1))
        def mrv2 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2))

        then:
        noExceptionThrown()
        mrv1.andExpect(status().isOk())
            .andExpect(jsonPath("\$.name").value("testme"))
            .andExpect(jsonPath("\$.metadataFilters").isArray())
            .andExpect(jsonPath("\$.metadataFilters", hasSize(0)))
        mrv2.andExpect(status().isOk())
            .andExpect(jsonPath("\$.name").value("testme"))
            .andExpect(jsonPath("\$.metadataFilters").isArray())
            .andExpect(jsonPath("\$.metadataFilters", hasSize(1)))
    }

    def "SHIBUI-1499"() {
        given:
        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'testme1499')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        def filter = new NameIdFormatFilter(name: 'nameIDFilter').with {
            it.nameIdFormatFilterTarget = new NameIdFormatFilterTarget().with {
                it.nameIdFormatFilterTargetType = ENTITY
                it.value = ['https://testme/sp']
                it
            }
            it
        }
        mr.metadataFilters.add(filter)
        testEntityManager.getEntityManager().getTransaction().begin()
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions")).andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")

        def mrv1 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id1))
        def mrv2 = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2))

        then:
        noExceptionThrown()
        mrv1.andExpect(status().isOk())
                .andExpect(jsonPath("\$.name").value("testme1499"))
                .andExpect(jsonPath("\$.metadataFilters").isArray())
                .andExpect(jsonPath("\$.metadataFilters", hasSize(0)))
        mrv2.andExpect(status().isOk())
                .andExpect(jsonPath("\$.name").value("testme1499"))
                .andExpect(jsonPath("\$.metadataFilters").isArray())
                .andExpect(jsonPath("\$.metadataFilters", hasSize(1)))
    }

    def "SHIBUI-1501"() {
        given:
        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'shibui-1501')
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        def filter = this.generator.entityAttributesFilter()
        mr.metadataFilters.add(filter)
        testEntityManager.getEntityManager().getTransaction().begin()
        def resolver = (metadataResolverRepository.save(mr) as MetadataResolver).withTraits AttributeReleaseAndOverrides
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        resolver.entityAttributesFilterIntoTransientRepresentation()

        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions")).andReturn().getResponse().getContentAsString()
        def id2 = JsonPath.read(resultStr, "\$.[1].id")
        def mrv2 = mapper.readValue(mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2)).andReturn().getResponse().getContentAsString(), MetadataResolver.class).withTraits AttributeReleaseAndOverrides

        expect:
        mrv2.metadataFilters.size() == 1
        mrv2.attributesRelease(0).size() == resolver.attributesRelease(0).size()
        mrv2.overrides(0).size() == resolver.overrides(0).size()
        mrv2.attributesRelease(0) == resolver.attributesRelease(0)
        mrv2.overrides(0) == resolver.overrides(0)
    }

    @Unroll
    def "SHIBUI-1509 with #urlConstructionScheme"() {
        MetadataResolver mr = new DynamicHttpMetadataResolver(name: randomAlphabetic(8)).with {
            it.metadataRequestURLConstructionScheme = urlConstructionScheme
            it
        }
        metadataResolverRepository.save(mr)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions")).andReturn().getResponse().getContentAsString()
        def id = JsonPath.read(resultStr, "\$.[0].id")
        def mrv = mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id))

        then:
        noExceptionThrown()

        where:
        urlConstructionScheme << [new RegexScheme(match: ".*"), new MetadataQueryProtocolScheme(), new TemplateScheme()]
    }


//    HERE is the original version of the test which ran using SpringBootTest and worked fine.
//    The DataJpa version doesn't work (and doesn't change the modified date (yet does the other audit stuff) not sure what to do with this
//
//    def "SHIBUI-1500"() {
//        given:
//        MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'shibui-1500')
//        mr = repository.save(mr)
//
//        when: 'add a filter'
//        def filter = new EntityRoleWhiteListFilter(name: 'shibui-1500', retainedRoles: ['role1'])
//        mr.addFilter(filter)
//        mr = repository.save(mr)
//
//        def allVersions = getAllMetadataResolverVersions(mr.resourceId, List)
//        def mrv1 = getMetadataResolverForVersion(mr.resourceId, allVersions.body[0].id, MetadataResolver)
//        def mrv2 = getMetadataResolverForVersion(mr.resourceId, allVersions.body[1].id, MetadataResolver)
//
//        then:
//        (mrv1.getBody() as MetadataResolver).modifiedDate < (mrv2.getBody() as MetadataResolver).modifiedDate
//    }
//    def "SHIBUI-1500"() {
//        given:
//        def MetadataResolver mr = new FileBackedHttpMetadataResolver(name: 'shibui-1500')
//        metadataResolverRepository.save(mr)
//        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
//
//        def orig = mapper.readValue(mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId())).andReturn().getResponse().getContentAsString(),  MetadataResolver.class).modifiedDate
//
//        def filter = new EntityRoleWhiteListFilter(name: 'shibui-1500', retainedRoles: ['role1'])
//        mr.metadataFilters.add(filter)
//        testEntityManager.getEntityManager().getTransaction().begin()
//        metadataResolverRepository.save(mr)
//        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
//
//        when:
//        def result = mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId() +"/Versions"))
//        def updated = mapper.readValue(mockMvc.perform(get("/api/MetadataResolvers/"+ mr.getResourceId())).andReturn().getResponse().getContentAsString(),  MetadataResolver.class).modifiedDate
//
//        then:
//        result.andExpect(status().isOk())
//                .andExpect(content().contentType(APPLICATION_JSON))
//                .andExpect(jsonPath("\$").isArray())
//                .andExpect(jsonPath("\$", hasSize(2)))
//
//        String resultStr = result.andReturn().getResponse().getContentAsString()
//
//        def id1 = JsonPath.read(resultStr, "\$.[0].id")
//        def id2 = JsonPath.read(resultStr, "\$.[1].id")
//        def mrv1Str = mapper.readValue(mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id1)).andReturn().getResponse().getContentAsString(),  MetadataResolver.class)
//        def mrv2Str = mapper.readValue(mockMvc.perform(get("/api/MetadataResolvers/" + mr.getResourceId() + "/Versions/" + id2)).andReturn().getResponse().getContentAsString(),  MetadataResolver.class)
//
//        orig.equals(mrv1Str.modifiedDate)
//        orig < updated
//    }

    @TestConfiguration
    private static class MRCVEILocalConfig {
        @Bean
        MetadataResolversController metadataResolversController(MetadataResolverRepository metadataResolverRepository, MetadataResolverValidationService metadataResolverValidationService,
                                                                MetadataResolverService metadataResolverService, MetadataResolversPositionOrderContainerService positionOrderContainerService,
                                                                IndexWriterService indexWriterService, org.opensaml.saml.metadata.resolver.MetadataResolver chainingMetadataResolver,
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
    }
}

trait AttributeReleaseAndOverrides {
    List<String> attributesRelease(int filterIndex) {
        (this.metadataFilters[filterIndex] as EntityAttributesFilter).attributeRelease
    }

    Map<String, Object> overrides(int filterIndex) {
        (this.metadataFilters[filterIndex] as EntityAttributesFilter).relyingPartyOverrides
    }
}