package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * @author Bill Smith (wsmith@unicon.net)
 */
@Entity
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Audited
public class MetadataQueryProtocolScheme extends MetadataRequestURLConstructionScheme {

    public MetadataQueryProtocolScheme() {
        type = "MetadataQueryProtocol";
    }

    private String transformRef;
}