package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;
import org.opensaml.xmlsec.encryption.support.EncryptionConstants;

@Entity
@Audited
@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = true)
public class MGF extends AbstractAlgorithmIdentifierType {
    public MGF() {
        setElementLocalName("MGF");
        setNamespaceURI(EncryptionConstants.XMLENC11_NS);
        setNamespacePrefix(EncryptionConstants.XMLENC11_PREFIX);
    }
}