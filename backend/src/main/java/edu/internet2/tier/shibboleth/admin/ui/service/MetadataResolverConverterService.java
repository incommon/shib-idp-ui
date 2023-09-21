package edu.internet2.tier.shibboleth.admin.ui.service;

import net.shibboleth.shared.component.ComponentInitializationException;
import net.shibboleth.shared.resolver.ResolverException;
import org.opensaml.saml.metadata.resolver.MetadataResolver;

import java.io.IOException;

/**
 * @author Bill Smith (wsmith@unicon.net)
 */
public interface MetadataResolverConverterService {
    MetadataResolver convertToOpenSamlRepresentation(edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.MetadataResolver resolver) throws IOException, ResolverException, ComponentInitializationException;
}