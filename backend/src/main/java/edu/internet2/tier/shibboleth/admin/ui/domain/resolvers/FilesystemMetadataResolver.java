package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;

/**
 * @author Bill Smith (wsmith@unicon.net)
 */
@Entity
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ToString
@Audited
public class FilesystemMetadataResolver extends MetadataResolver {
    public FilesystemMetadataResolver() {
        type = "FilesystemMetadataResolver";
    }

    private String metadataFile;

    @Embedded
    private ReloadableMetadataResolverAttributes reloadableMetadataResolverAttributes;
}