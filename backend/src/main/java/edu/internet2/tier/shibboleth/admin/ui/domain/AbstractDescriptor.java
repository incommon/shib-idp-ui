package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;
import org.opensaml.core.xml.XMLObject;
import org.opensaml.saml.saml2.common.CacheableSAMLObject;
import org.opensaml.saml.saml2.common.TimeBoundSAMLObject;
import org.opensaml.xmlsec.signature.SignableXMLObject;
import org.opensaml.xmlsec.signature.Signature;

import javax.annotation.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@MappedSuperclass
@EqualsAndHashCode(callSuper = true)
@Audited
public abstract class AbstractDescriptor extends AbstractAttributeExtensibleXMLObject implements CacheableSAMLObject, TimeBoundSAMLObject, SignableXMLObject {
    private Long cacheDuration;

    private LocalDateTime validUntil;

    private boolean isSigned;

    private String signatureReferenceID;

    @OneToOne(cascade = CascadeType.ALL)
    private Extensions extensions;

    @Override
    public boolean isValid() {
        if (null == validUntil) {
            return true;
        }
        return LocalDateTime.now().isBefore(this.validUntil);
    }

    @Override
    public Duration getCacheDuration() {
        return null == cacheDuration ? null : Duration.ofMillis(cacheDuration);
    }

    @Override
    public void setCacheDuration(@Nullable final Duration duration) {
        if (duration == null) {
            cacheDuration = null;
        } else {
            cacheDuration = duration.toMillis();
        }
    }

    @Override
    public Instant getValidUntil() {
        return null == validUntil ? null : this.validUntil.toInstant(ZoneOffset.UTC);
    }

    @Override
    public void setValidUntil(Instant validUntilInstant) {
        this.validUntil = validUntilInstant == null ? null : LocalDateTime.ofInstant(validUntilInstant, ZoneOffset.UTC);
    }

    @Override
    public boolean isSigned() {
        return isSigned;
    }

    public void setIsSigned(boolean isSigned) {
        this.isSigned = isSigned;
    }

    public Extensions getExtensions() {
        return extensions;
    }

    public void setExtensions(org.opensaml.saml.saml2.metadata.Extensions extensions) {
        this.extensions = (Extensions)extensions;
    }

    public String getSignatureReferenceID() {
        return signatureReferenceID;
    }

    public void setSignatureReferenceID(String signatureReferenceID) {
        this.signatureReferenceID = signatureReferenceID;
    }

    @Nullable
    @Override
    public Signature getSignature() {
        return null; //TODO signing xml, so generate xml and pass through signing method here or dto layer?
    }

    @Override
    public void setSignature(@Nullable Signature signature) {
        //TODO see above need to generate xml and pass through signing method here or in dto layer?
    }

    @Nullable
    public List<XMLObject> getOrderedChildren() {

        return null; //TODO ?
    }
}