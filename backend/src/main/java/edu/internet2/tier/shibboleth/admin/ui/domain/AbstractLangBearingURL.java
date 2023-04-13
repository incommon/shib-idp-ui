package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import org.hibernate.envers.Audited;
import org.opensaml.saml.saml2.metadata.LocalizedURI;

import javax.annotation.Nullable;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
abstract class AbstractLangBearingURL extends XSURI implements LocalizedURI {
    @Column(name = "informationUrlXmlLang")
    private String xmlLang;

    @Nullable
    @Override
    public String getXMLLang() {
        return this.xmlLang;
    }

    @Override
    public void setXMLLang(@Nullable String xmlLang) {
        this.xmlLang = xmlLang;
    }
}