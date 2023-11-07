package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Transient;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;
import org.opensaml.core.xml.schema.XSBooleanValue;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class XSBoolean extends AbstractXMLObject implements org.opensaml.core.xml.schema.XSBoolean {
    private String storedValue;

    @Nullable
    @Override
    @Transient
    public XSBooleanValue getValue() {
        return XSBooleanValue.valueOf(this.storedValue);
    }

    @Override
    public void setValue(@Nullable XSBooleanValue value) {
        this.storedValue = value.getValue().toString();
    }

    public String getStoredValue() {
        return storedValue;
    }

    public void setStoredValue(String storedValue) {
        this.storedValue = storedValue;
    }

    @Override
    public String toString() {
        return "XSBoolean{" +
                "storedValue='" + storedValue + '\'' +
                '}';
    }
}