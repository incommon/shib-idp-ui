package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class InformationURL extends AbstractLangBearingURL implements org.opensaml.saml.ext.saml2mdui.InformationURL {
}