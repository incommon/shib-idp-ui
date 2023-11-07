package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;

import java.util.List;

/**
 * @author Bill Smith (wsmith@unicon.net)
 */
@Entity
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ToString
@Audited
public class DynamicHttpMetadataResolver extends MetadataResolver {
    public static final String DEFAULT_TIMEOUT = "PT5S";

    @Embedded
    private DynamicMetadataResolverAttributes dynamicMetadataResolverAttributes;

    @Embedded
    private HttpMetadataResolverAttributes httpMetadataResolverAttributes;

    private Integer maxConnectionsTotal = 100;

    private Integer maxConnectionsPerRoute = 100;

    @ElementCollection
    @OrderColumn
    private List<String> supportedContentTypes;

    @OneToOne(cascade = CascadeType.ALL)
    private MetadataRequestURLConstructionScheme metadataRequestURLConstructionScheme;

    public DynamicHttpMetadataResolver() {
        type = "DynamicHttpMetadataResolver";
        this.httpMetadataResolverAttributes = new HttpMetadataResolverAttributes();
        this.dynamicMetadataResolverAttributes = new DynamicMetadataResolverAttributes();
    }
}