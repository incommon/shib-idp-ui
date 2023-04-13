package edu.internet2.tier.shibboleth.admin.ui.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.jayway.jsonpath.JsonPath
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.domain.EntityDescriptor
import edu.internet2.tier.shibboleth.admin.ui.domain.Organization
import edu.internet2.tier.shibboleth.admin.ui.domain.OrganizationDisplayName
import edu.internet2.tier.shibboleth.admin.ui.domain.OrganizationName
import edu.internet2.tier.shibboleth.admin.ui.domain.OrganizationURL
import edu.internet2.tier.shibboleth.admin.ui.envers.EnversVersionServiceSupport
import edu.internet2.tier.shibboleth.admin.ui.opensaml.OpenSamlObjects
import edu.internet2.tier.shibboleth.admin.ui.security.model.Group
import edu.internet2.tier.shibboleth.admin.ui.security.model.Ownership
import edu.internet2.tier.shibboleth.admin.ui.security.model.Role
import edu.internet2.tier.shibboleth.admin.ui.security.model.User
import edu.internet2.tier.shibboleth.admin.ui.security.repository.OwnershipRepository
import edu.internet2.tier.shibboleth.admin.ui.service.EntityDescriptorService
import edu.internet2.tier.shibboleth.admin.ui.service.EntityDescriptorVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.EntityService
import edu.internet2.tier.shibboleth.admin.ui.service.EnversEntityDescriptorVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.EnversMetadataResolverVersionService
import edu.internet2.tier.shibboleth.admin.ui.service.JPAEntityDescriptorServiceImpl
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverVersionService
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import edu.internet2.tier.shibboleth.admin.util.EntityDescriptorConversionUtils
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestTemplate
import spock.lang.Subject

import static org.hamcrest.Matchers.hasSize
import static org.springframework.http.MediaType.APPLICATION_JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * Because the audit records are done with hibernate envers (which is done by a listener after a transaction commit), we have to jump
 * through some hoops to get this to work like it should in this DataJPATest
 * Use the TestEntityManager to get the versions saved to the db
 */
@ContextConfiguration(classes=[EDCLocalConfig])
class EntityDescriptorVersionControllerTests extends AbstractBaseDataJpaTest {
    @Autowired
    private TestEntityManager testEntityManager

    @Autowired
    EntityService entityService

    @Autowired
    JPAEntityDescriptorServiceImpl jpaEntityDescriptorService

    @Autowired
    ObjectMapper mapper

    @Autowired
    OpenSamlObjects openSamlObjects

    @Autowired
    OwnershipRepository ownershipRepository

    @Autowired
    EntityDescriptorVersionService versionService

    def Group gb
    def mockMvc
    def mockRestTemplate = Mock(RestTemplate)
    def resId

    @Subject
    def controller

    @Transactional
    def setup() {
        openSamlObjects.init()

        gb = new Group()
        gb.setResourceId("testingGroupBBB")
        gb.setName("Group BBB")
        gb.setValidationRegex("^(?:https?:\\/\\/)?(?:[^.]+\\.)?shib\\.org(\\/.*)?\$")
        gb = groupService.createGroup(gb)

        controller = new EntityDescriptorController(versionService)
        controller.openSamlObjects = openSamlObjects
        controller.entityDescriptorService = jpaEntityDescriptorService
        controller.restTemplate = mockRestTemplate

        mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new PersistentEntityControllerExceptionHandler()).build()

        Optional<Role> userRole = roleRepository.findByName("ROLE_USER")
        User user = new User(username: "someUser", roles:[userRole.get()], password: "foo")
        user.setGroup(gb)
        userService.save(user)

        EntityDescriptorConversionUtils.setOpenSamlObjects(openSamlObjects)
        EntityDescriptorConversionUtils.setEntityService(entityService)
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    @Transactional
    def 'SHIBUI-1414'() {
        given:
        EntityDescriptor ed = createEntityDescriptor()
        resId = ed.getResourceId()

        testEntityManager.getEntityManager().getTransaction().begin()
        ed.setOrganization(new Organization().with {
            it.organizationNames = [new OrganizationName(value: 'testme', XMLLang: 'en')]
            it.organizationDisplayNames = [new OrganizationDisplayName(value: 'testme', XMLLang: 'en')]
            it.organizationURLs = [new OrganizationURL(value: 'http://testme.org', XMLLang: 'en')]
            it
        })
        entityDescriptorRepository.saveAndFlush(ed)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        testEntityManager.getEntityManager().getTransaction().begin()

        when:
        def result = mockMvc.perform(get("/api/EntityDescriptor/" + resId + "/Versions"))
        def allVersions = mapper.readValue(result.andReturn().getResponse().getContentAsString(), List.class)

        String edv1 = mockMvc.perform(get("/api/EntityDescriptor/" + resId + "/Versions/" + allVersions.get(0).id)).andReturn().getResponse().getContentAsString()
        String edv2 = mockMvc.perform(get("/api/EntityDescriptor/" + resId + "/Versions/" + allVersions.get(1).id)).andReturn().getResponse().getContentAsString()

        def v2Version = new JsonSlurper().parseText(edv2).get("version")
        def aedv1 = new JsonSlurper().parseText(edv1).with {
            it.put('version', v2Version)
            it
        }.with {
            JsonOutput.toJson(it)
        }

        def response = mockMvc.perform(put("/api/EntityDescriptor/" + resId).contentType(APPLICATION_JSON).content(aedv1))

        then:
        response.andExpect(status().isOk())
        noExceptionThrown()
    }

    def "GET /api/EntityDescriptor/{resourceId}/Versions with non-existent entity descriptor"() {
        when:
        def result = mockMvc.perform(get("/api/EntityDescriptor/non-existent-ed-id/Versions"))

        then:
        result.andExpect(status().isNotFound())
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    @Transactional
    def "GET /api/EntityDescriptor/{resourceId}/Versions with 1 entity descriptor version"() {
        given:
        EntityDescriptor ed = createEntityDescriptor()

        when:
        def result = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions"))

        then:
        result.andExpect(status().isOk())
              .andExpect(content().contentType(APPLICATION_JSON))
              .andExpect(jsonPath("\$").isArray())
              .andExpect(jsonPath("\$", hasSize(1)))
              .andExpect(jsonPath("\$.[0].id").exists())
              .andExpect(jsonPath("\$.[0].creator").isEmpty())
              .andExpect(jsonPath("\$.[0].date").exists())
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    @Transactional
    def "GET /api/EntityDescriptor/{resourceId}/Versions with 2 entity descriptor versions"() {
        given:
        EntityDescriptor ed = createEntityDescriptor()

        //Will created a second version for UPDATE revision
        testEntityManager.getEntityManager().getTransaction().begin()
        ed.serviceEnabled = true
        entityDescriptorRepository.save(ed)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def result = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions"))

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

    @WithMockUser(value = "someUser", roles = ["USER"])
    @Transactional
    def "GET /api/EntityDescriptor/{resourceId}/Versions/{version} for non existent version"() {
        given:
        EntityDescriptor ed = createEntityDescriptor()

        when:
        def result = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions/1000"))

        then:
        result.andExpect(status().isNotFound())
    }

    @WithMockUser(value = "someUser", roles = ["USER"])
    @Transactional
    def "GET /api/EntityDescriptor/{resourceId}/Versions with 2 entity descriptor versions"() {
        given:
        EntityDescriptor ed = createEntityDescriptor()

        //Will created a second version for UPDATE revision
        testEntityManager.getEntityManager().getTransaction().begin()
        ed.serviceProviderName = 'SP2'
        entityDescriptorRepository.save(ed)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version

        when:
        def resultStr = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions")).andReturn().getResponse().getContentAsString()

        def id1 = JsonPath.read(resultStr, "\$.[0].id")
        def id2 = JsonPath.read(resultStr, "\$.[1].id")

        def edv1 = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions/" + id1))
        def edv2 = mockMvc.perform(get("/api/EntityDescriptor/" + ed.getResourceId() + "/Versions/" + id2))

        then:
        edv1.andExpect(status().isOk()).andExpect(jsonPath("\$.serviceProviderName").value("SP1"))
        edv2.andExpect(status().isOk()).andExpect(jsonPath("\$.serviceProviderName").value("SP2"))
    }

    private EntityDescriptor createEntityDescriptor() {
        EntityDescriptor ed = new EntityDescriptor(entityID: 'https://shib.org/foo', idOfOwner: 'testingGroupBBB', serviceProviderName: 'SP1')
        ownershipRepository.deleteEntriesForOwnedObject(ed);
        ownershipRepository.save(new Ownership(gb, ed));
        ed = entityDescriptorRepository.save(ed)
        testEntityManager.getEntityManager().getTransaction().commit() // get envers to write version
        return ed;
    }

    @TestConfiguration
    private static class EDCLocalConfig {
        @Bean
        EntityDescriptorVersionService entityDescriptorVersionService(EnversVersionServiceSupport support, EntityDescriptorService entityDescriptorService) {
            return new EnversEntityDescriptorVersionService(support, entityDescriptorService)
        }

        @Bean
        MetadataResolverVersionService metadataResolverVersionService(EnversVersionServiceSupport support) {
            return new EnversMetadataResolverVersionService(support)
        }

        @Bean
        EnversVersionServiceSupport enversVersionServiceSupport(EntityManager entityManager) {
            return new EnversVersionServiceSupport(entityManager)
        }
    }
}