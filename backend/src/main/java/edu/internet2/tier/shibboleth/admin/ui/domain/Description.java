package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import lombok.EqualsAndHashCode;
import org.hibernate.Length;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class Description extends AbstractXMLObject implements org.opensaml.saml.ext.saml2mdui.Description {

    @Column(name = "descriptionXMLLang")
    private String xmlLang;

    @Column(name = "descriptionValue", length = Length.LOB_DEFAULT)
    private String value;

    @Nullable
    @Override
    public String getXMLLang() {
        return this.xmlLang;
    }

    @Override
    public void setXMLLang(@Nullable String xmlLang) {
        this.xmlLang = xmlLang;
    }

    @Nullable
    @Override
    public String getValue() {
        return this.value;
    }

    @Override
    public void setValue(@Nullable String value) {
        this.value = value;
    }
}