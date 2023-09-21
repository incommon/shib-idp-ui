package edu.internet2.tier.shibboleth.admin.ui.service

import com.fasterxml.jackson.databind.ObjectMapper
import edu.internet2.tier.shibboleth.admin.ui.AbstractBaseDataJpaTest
import edu.internet2.tier.shibboleth.admin.ui.domain.frontend.EntityDescriptorRepresentation
import edu.internet2.tier.shibboleth.admin.ui.domain.oidc.DynamicRegistrationInfo
import edu.internet2.tier.shibboleth.admin.ui.domain.oidc.GrantType
import edu.internet2.tier.shibboleth.admin.ui.security.repository.DynamicRegistrationInfoRepository
import edu.internet2.tier.shibboleth.admin.ui.util.RandomGenerator
import edu.internet2.tier.shibboleth.admin.ui.util.TestObjectGenerator
import edu.internet2.tier.shibboleth.admin.ui.util.WithMockAdmin
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.json.JacksonTester
import org.springframework.context.annotation.PropertySource

@PropertySource("classpath:application.yml")
class JPADynamicRegistrationServiceImplTests extends AbstractBaseDataJpaTest {
    @Autowired
    EntityService entityService

    @Autowired
    ObjectMapper mapper

    @Autowired
    JPADynamicRegistrationServiceImpl service

    @Autowired
    TestObjectGenerator testObjectGenerator

    RandomGenerator generator
    JacksonTester<EntityDescriptorRepresentation> jacksonTester

    @Autowired
    DynamicRegistrationInfoRepository repository

//    @Transactional
//    def setup() {
//        Group ga = new Group()
//        ga.setResourceId("testingGroupAAA")
//        ga.setName("Group AAA")
//        ga = groupService.createGroup(ga)
//
//        Group gb = new Group()
//        gb.setResourceId("testingGroupBBB")
//        gb.setName("Group BBB")
//        gb = groupService.createGroup(gb)
//
//        Optional<Role> userRole = roleRepository.findByName("ROLE_USER")
//        User user = new User(username: "someUser", roles:[userRole.get()], password: "foo")
//        user.setGroup(gb)
//        userService.save(user)
//    }

    @WithMockAdmin
    def 'getDisabledDynamicRegistrations'() {
        given:
        def dynReg = new DynamicRegistrationInfo(resourceId: 'uuid-1', enabled: false, idOfOwner: "admingroup", applicationType: 'apptype',
                approved: true, contacts: 'contacts', jwks: 'jwks', logoUri: 'logouri', policyUri: 'policyuri',
                redirectUris: 'redirecturis', responseTypes: 'responsetypes', scope: 'scope', subjectType: 'subjecttype',
                tokenEndpointAuthMethod: 'token', tosUri: 'tosuri', grantType: GrantType.implicit)
        repository.saveAndFlush(dynReg)

        when:
        List<DynamicRegistrationInfo> dris = service.getDisabledDynamicRegistrations()

        then:
        dris.size() == 1

        when:
        dynReg = new DynamicRegistrationInfo(resourceId: 'uuid-2', enabled: true, idOfOwner: "admingroup", applicationType: 'apptype',
                approved: true, contacts: 'contacts', jwks: 'jwks', logoUri: 'logouri', policyUri: 'policyuri',
                redirectUris: 'redirecturis', responseTypes: 'responsetypes', scope: 'scope', subjectType: 'subjecttype',
                tokenEndpointAuthMethod: 'token', tosUri: 'tosuri', grantType: GrantType.implicit)
        repository.saveAndFlush(dynReg)

        then:
        service.getDisabledDynamicRegistrations().size() == 1
    }
}