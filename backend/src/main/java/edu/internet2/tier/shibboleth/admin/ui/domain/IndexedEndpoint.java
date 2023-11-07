package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;
import org.opensaml.core.xml.schema.XSBooleanValue;


@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class IndexedEndpoint extends Endpoint implements org.opensaml.saml.saml2.metadata.IndexedEndpoint {

    private Integer endpointIndex;

    private Boolean isDefault;

    @Override
    public Integer getIndex() {
        return endpointIndex;
    }

    @Override
    public void setIndex(Integer index) {
        this.endpointIndex = index;
    }

    @Override
    public Boolean isDefault() {
        return isDefault;
    }

    @Override
    public XSBooleanValue isDefaultXSBoolean() {
        if (this.isDefault == null || !this.isDefault) {
            return null;
        }
        return XSBooleanValue.valueOf("true");
    }

    @Override
    public void setIsDefault(Boolean aBoolean) {
        this.isDefault = aBoolean;
    }

    @Override
    public void setIsDefault(XSBooleanValue xsBooleanValue) {
        this.isDefault = xsBooleanValue.getValue();
    }
}