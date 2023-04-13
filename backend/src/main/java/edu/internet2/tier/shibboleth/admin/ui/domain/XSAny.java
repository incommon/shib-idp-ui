package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Transient;
import lombok.EqualsAndHashCode;
import org.hibernate.Length;
import org.hibernate.envers.Audited;
import org.opensaml.core.xml.util.AttributeMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@Entity
@EqualsAndHashCode(callSuper = true, exclude = {"unknownAttributes"})
@Audited
public class XSAny extends AbstractElementExtensibleXMLObject implements org.opensaml.core.xml.schema.XSAny {
    @Column(name = "text_context", length = Length.LOB_DEFAULT)
    private String textContext;

    //TODO: implement. this at the underlying level is a just a Map<QName,String>
    @Transient
    private AttributeMap unknownAttributes;

    protected XSAny() {
        this.unknownAttributes = new AttributeMap(this);
    }

    @Nullable
    @Override
    public String getTextContent() {
        return this.textContext;
    }

    @Override
    public void setTextContent(@Nullable String newContent) {
        this.textContext = newContent;
    }

    @Nonnull
    @Override
    public AttributeMap getUnknownAttributes() {
        return this.unknownAttributes;
    }
}