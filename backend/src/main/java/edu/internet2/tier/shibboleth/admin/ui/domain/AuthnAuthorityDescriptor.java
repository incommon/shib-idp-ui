package edu.internet2.tier.shibboleth.admin.ui.domain;

import com.google.common.collect.Lists;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import lombok.EqualsAndHashCode;

import java.util.List;


@Entity
@EqualsAndHashCode(callSuper = true)
public class AuthnAuthorityDescriptor extends RoleDescriptor implements org.opensaml.saml.saml2.metadata.AuthnAuthorityDescriptor {

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "authnauthdesc_authnqueryserv_id")
    @OrderColumn
    private List<AuthnQueryService> authnQueryServices;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "authnauthdesc_assertidreqserv_id")
    @OrderColumn
    private List<AssertionIDRequestService> assertionIDRequestServices;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "authnauthdesc_nameidfmt_id")
    @OrderColumn
    private List<NameIDFormat> nameIDFormats;

    @Override
    public List<org.opensaml.saml.saml2.metadata.AuthnQueryService> getAuthnQueryServices() {
        return Lists.newArrayList(authnQueryServices);
    }

    public void setAuthnQueryServices(List<AuthnQueryService> authnQueryServices) {
        this.authnQueryServices = authnQueryServices;
    }

    @Override
    public List<org.opensaml.saml.saml2.metadata.AssertionIDRequestService> getAssertionIDRequestServices() {
        return Lists.newArrayList(assertionIDRequestServices);
    }

    public void setAssertionIDRequestServices(List<AssertionIDRequestService> assertionIDRequestServices) {
        this.assertionIDRequestServices = assertionIDRequestServices;
    }

    @Override
    public List<org.opensaml.saml.saml2.metadata.NameIDFormat> getNameIDFormats() {
        return Lists.newArrayList(nameIDFormats);
    }

    public void setNameIDFormats(List<NameIDFormat> nameIDFormats) {
        this.nameIDFormats = nameIDFormats;
    }
}