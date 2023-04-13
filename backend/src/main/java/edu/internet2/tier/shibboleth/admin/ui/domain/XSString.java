package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class XSString extends AbstractXMLObject implements org.opensaml.core.xml.schema.XSString {
    private String xsStringvalue;

    @Nullable
    @Override
    public String getValue() {
        return this.xsStringvalue;
    }

    @Override
    public void setValue(@Nullable String newValue) {
        this.xsStringvalue = newValue;
    }
}