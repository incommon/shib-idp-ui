package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class ServiceName extends LocalizedName implements org.opensaml.saml.saml2.metadata.ServiceName {

}