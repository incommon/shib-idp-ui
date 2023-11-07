package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class XSURI extends AbstractXMLObject implements org.opensaml.core.xml.schema.XSURI {
    @Column(name = "xsuriValue")
    private String uri;

    @Nullable
    @Override
    public String getURI() {
        return this.uri;
    }

    @Override
    public void setURI(@Nullable String uri) {
        this.uri = uri;
    }
}