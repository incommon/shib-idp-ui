package edu.internet2.tier.shibboleth.admin.ui.domain.filters;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;

@Entity
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ToString
@Audited
public class EntityRoleWhiteListFilter extends MetadataFilter {

    public EntityRoleWhiteListFilter() {
        type = "EntityRoleWhiteList";
    }

    private Boolean removeRolelessEntityDescriptors = true;

    private Boolean removeEmptyEntitiesDescriptors = true;

    @ElementCollection
    @CollectionTable(name="RETAINED_ROLES", joinColumns=@JoinColumn(name="ENTITY_ROLE_WHITELIST_FILTER_ID"))
    @Column(name="RETAINED_ROLE")
    @OrderColumn
    private List<String> retainedRoles = new ArrayList<>();
    
    private EntityRoleWhiteListFilter updateConcreteFilterTypeData(EntityRoleWhiteListFilter filterToBeUpdated) {
        filterToBeUpdated.setRemoveEmptyEntitiesDescriptors(getRemoveEmptyEntitiesDescriptors());
        filterToBeUpdated.setRemoveRolelessEntityDescriptors(getRemoveRolelessEntityDescriptors());
        filterToBeUpdated.setRetainedRoles(getRetainedRoles());
        return filterToBeUpdated;
    }

    @Override
    public MetadataFilter updateConcreteFilterTypeData(MetadataFilter filterToBeUpdated) {
        return updateConcreteFilterTypeData((EntityRoleWhiteListFilter) filterToBeUpdated);
    }
}