package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;

@Entity
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ToString
@Audited
public class ExternalMetadataResolver extends MetadataResolver {
    @Column
    private String description;

    public ExternalMetadataResolver() {
        type = "ExternalMetadataResolver";
    }
}