package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class XSInteger extends AbstractXMLObject implements org.opensaml.core.xml.schema.XSInteger {
    private int intValue;

    @Nullable
    @Override
    public Integer getValue() {
        return this.intValue;
    }

    @Override
    public void setValue(@Nullable Integer newValue) {
        this.intValue = newValue;
    }
}