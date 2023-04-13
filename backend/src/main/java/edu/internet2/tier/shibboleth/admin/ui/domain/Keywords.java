package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderColumn;
import lombok.EqualsAndHashCode;

import javax.annotation.Nullable;
import java.util.List;

@Entity
@EqualsAndHashCode(callSuper = true)
public class Keywords extends AbstractXMLObject implements org.opensaml.saml.ext.saml2mdui.Keywords {
    @ElementCollection
    @OrderColumn
    private List<String> keywords;
    private String xmlLang;

    @Override
    public List<String> getKeywords() {
        return this.keywords;
    }

    @Override
    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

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