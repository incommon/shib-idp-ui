package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class ClasspathMetadataResource {
    // renamed from "file" to work with SQLServer
    private String fileResource;
}