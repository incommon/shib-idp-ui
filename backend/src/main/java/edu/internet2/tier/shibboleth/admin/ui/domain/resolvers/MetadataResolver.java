package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import edu.internet2.tier.shibboleth.admin.ui.domain.AbstractAuditable;
import edu.internet2.tier.shibboleth.admin.ui.domain.ActivatableType;
import edu.internet2.tier.shibboleth.admin.ui.domain.IActivatable;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilter;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.MetadataFilter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Transient;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static edu.internet2.tier.shibboleth.admin.ui.domain.ActivatableType.METADATA_RESOLVER;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@EqualsAndHashCode(callSuper = true, exclude = {"version", "versionModifiedTimestamp"})
@NoArgsConstructor
@Getter
@Setter
@ToString
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "@type", visible = true)
@JsonSubTypes({@JsonSubTypes.Type(value = LocalDynamicMetadataResolver.class, name = "LocalDynamicMetadataResolver"),
        @JsonSubTypes.Type(value = FileBackedHttpMetadataResolver.class, name = "FileBackedHttpMetadataResolver"),
        @JsonSubTypes.Type(value = DynamicHttpMetadataResolver.class, name = "DynamicHttpMetadataResolver"),
        @JsonSubTypes.Type(value = FilesystemMetadataResolver.class, name = "FilesystemMetadataResolver"),
        @JsonSubTypes.Type(value = ResourceBackedMetadataResolver.class, name = "ResourceBackedMetadataResolver"),
        @JsonSubTypes.Type(value = ExternalMetadataResolver.class, name = "ExternalMetadataResolver")})
@Audited
@AuditOverride(forClass = AbstractAuditable.class)
public class MetadataResolver extends AbstractAuditable implements IActivatable {

    @JsonProperty("@type")
    @Transient
    String type = "BaseMetadataResolver";

    @Column(unique = true)
    private String name;

    @Column(unique = true)
    private String resourceId = UUID.randomUUID().toString();

    @Column(unique = true)
    private String xmlId;

    private Boolean enabled;

    private Boolean requireValidMetadata;

    private Boolean failFastInitialization;

    private Integer sortKey;

    private String criterionPredicateRegistryRef;

    private Boolean useDefaultPredicateRegistry;

    private Boolean satisfyAnyPredicates;

    private Boolean doInitialization;

    @JsonIgnore
    private Long versionModifiedTimestamp;

    @OneToMany(cascade = CascadeType.ALL)
    @OrderColumn
    private List<MetadataFilter> metadataFilters = new ArrayList<>();

    @Transient
    private Integer version;

    public void addFilter(MetadataFilter metadataFilter) {
        //To make sure that Spring Data auditing infrastructure recognizes update and "touched" modifiedDate
        markAsModified();
        this.metadataFilters.add(metadataFilter);
    }

    public void entityAttributesFilterIntoTransientRepresentation() {
        //expose explicit API to call to convert into transient representation
        //used in unit/integration tests where JPA's @PostLoad callback execution engine is not available
        this.metadataFilters
                        .stream()
                        .filter(EntityAttributesFilter.class::isInstance)
                        .map(EntityAttributesFilter.class::cast)
                        .forEach(EntityAttributesFilter::intoTransientRepresentation);
    }

    @Override
    @JsonIgnore
    public ActivatableType getActivatableType() {
        return METADATA_RESOLVER;
    }

    public Boolean getDoInitialization() {
        return doInitialization == null ? false : doInitialization;
    }

    @JsonGetter("version")
    public int getVersion() {
        if (this.version != null && this.version != 0 ) {
            return this.version;
        }
        return this.hashCode();
    }

    public void markAsModified() {
        this.versionModifiedTimestamp = System.currentTimeMillis();
    }
}