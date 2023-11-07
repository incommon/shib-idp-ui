package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class OrganizationURL extends AbstractXMLObject implements org.opensaml.saml.saml2.metadata.OrganizationURL {

    private String xMLLang;

    @Column(name="uri_value")
    private String uri;

    @Nullable
    @Override
    public String getXMLLang() {
        return xMLLang; //TODO implement langbearing used x2
    }

    @Override
    public void setXMLLang(@Nullable String xmlLang) {
        this.xMLLang = xmlLang;
    }

    @Nullable
    @Override
    public String getURI() {
        return uri;
    }

    @Override
    public void setURI(@Nullable String uri) {
        this.uri = uri;
    }
}