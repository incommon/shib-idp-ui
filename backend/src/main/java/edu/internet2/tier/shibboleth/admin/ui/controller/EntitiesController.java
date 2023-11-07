package edu.internet2.tier.shibboleth.admin.ui.controller;

import edu.internet2.tier.shibboleth.admin.ui.domain.frontend.EntityDescriptorRepresentation;
import edu.internet2.tier.shibboleth.admin.ui.opensaml.OpenSamlObjects;
import edu.internet2.tier.shibboleth.admin.ui.repository.EntityDescriptorRepository;
import edu.internet2.tier.shibboleth.admin.ui.service.EntityDescriptorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.shibboleth.shared.resolver.ResolverException;
import org.apache.http.client.utils.DateUtils;
import org.opensaml.core.xml.io.MarshallingException;
import org.opensaml.saml.saml2.metadata.EntityDescriptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

/**
 * EntitiesController is here to meet the requirements for this project being an MDQ. Despite similar logic to the
 * EntitiesDescriptorController, the required endpoints that make this project an MDQ server are served by this controller.
 */
@RestController
@RequestMapping(value = { "/" }, // per protocol - https://spaces.at.internet2.edu/display/MDQ/Metadata+Query+Protocol
                method = RequestMethod.GET)
@Slf4j
@Tags(value = {@Tag(name = "MDQ")})
public class EntitiesController {
    @Autowired
    private EntityDescriptorService entityDescriptorService;

    @Autowired
    private OpenSamlObjects openSamlObjects;
    
    @Autowired
    private EntityDescriptorRepository entityDescriptorRepository;

    @RequestMapping(value = "/entities", produces = "application/xml")
    @Operation(description = "Endpoint based on the MDQ spec to return all entity's information. see: https://spaces.at.internet2.edu/display/MDQ/Metadata+Query+Protocol",
               summary = "Return all the entities from the entity's id", method = "GET")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getAllXml() throws MarshallingException, ResolverException, UnsupportedEncodingException {
        List<edu.internet2.tier.shibboleth.admin.ui.domain.EntityDescriptor> entityDescriptors = entityDescriptorRepository.findAll();
        if (entityDescriptors == null || entityDescriptors.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        StringBuilder result = new StringBuilder();
        entityDescriptors.forEach(entityDescriptor -> {
            try {
                final String xml = this.openSamlObjects.marshalToXmlString(entityDescriptor);
                result.append(xml);
            }
            catch (MarshallingException e) {
                throw new RuntimeException(e);
            }
        });
        String xmlDeclarationClean = result.toString().replace("<?xml version=\"1.0\" encoding=\"UTF-8\"?>","");
        return new ResponseEntity<>("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + xmlDeclarationClean, new HttpHeaders(), HttpStatus.OK);
    }

    @RequestMapping(value = "/entities/{entityId:.*}")
    @Operation(description = "Endpoint based on the MDQ spec to return a single entity's information. see: https://spaces.at.internet2.edu/display/MDQ/Metadata+Query+Protocol",
               summary = "Return a single entity from the entity's id", method = "GET")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getOne(final @PathVariable String entityId, HttpServletRequest request) throws UnsupportedEncodingException, ResolverException {
        EntityDescriptor entityDescriptor = this.getEntityDescriptor(entityId);
        if (entityDescriptor == null) {
            return ResponseEntity.notFound().build();
        }
        EntityDescriptorRepresentation entityDescriptorRepresentation = entityDescriptorService.createRepresentationFromDescriptor(entityDescriptor);
        HttpHeaders headers = new HttpHeaders();
        headers.set("Last-Modified", formatModifiedDate(entityDescriptorRepresentation));
        return new ResponseEntity<>(entityDescriptorRepresentation, headers, HttpStatus.OK);
    }

    private String formatModifiedDate(EntityDescriptorRepresentation entityDescriptorRepresentation) {
        Instant instant = entityDescriptorRepresentation.getModifiedDateAsDate().toInstant(ZoneOffset.UTC);
        Date date = Date.from(instant);     
        return DateUtils.formatDate(date, DateUtils.PATTERN_RFC1123);
    }

    @RequestMapping(value = "/entities/{entityId:.*}", produces = "application/xml")
    @Operation(description = "Endpoint based on the MDQ spec to return a single entity's information. see: https://spaces.at.internet2.edu/display/MDQ/Metadata+Query+Protocol",
               summary = "Return a single entity from the entity's id", method = "GET")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getOneXml(final @PathVariable String entityId) throws MarshallingException, ResolverException, UnsupportedEncodingException {
        EntityDescriptor entityDescriptor = this.getEntityDescriptor(entityId);
        if (entityDescriptor == null) {
            return ResponseEntity.notFound().build();
        }
        final String xml = this.openSamlObjects.marshalToXmlString(entityDescriptor);
        EntityDescriptorRepresentation entityDescriptorRepresentation = entityDescriptorService.createRepresentationFromDescriptor(entityDescriptor);
        HttpHeaders headers = new HttpHeaders();
        headers.set("Last-Modified", formatModifiedDate(entityDescriptorRepresentation));
        return new ResponseEntity<>(xml, headers, HttpStatus.OK);
    }

    private EntityDescriptor getEntityDescriptor(final String entityId) throws ResolverException, UnsupportedEncodingException {
        String decodedEntityId = URLDecoder.decode(entityId, "UTF-8");
        EntityDescriptor entityDescriptor = entityDescriptorRepository.findByEntityID(decodedEntityId);
        // TODO: we need to clean this up sometime
        if (entityDescriptor instanceof edu.internet2.tier.shibboleth.admin.ui.domain.EntityDescriptor) {
            ((edu.internet2.tier.shibboleth.admin.ui.domain.EntityDescriptor) entityDescriptor).setResourceId(null);
        }
        return entityDescriptor;
    }
}