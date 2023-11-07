package edu.internet2.tier.shibboleth.admin.ui.envers;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.DefaultTrackingModifiedEntitiesRevisionEntity;
import org.hibernate.envers.RevisionEntity;

/**
 * Extension of the default envers revision entity to track authenticated principals
 */
@Entity
@RevisionEntity(PrincipalEnhancingRevisionListener.class)
@Getter
@Setter
public class PrincipalAwareRevisionEntity extends DefaultTrackingModifiedEntitiesRevisionEntity {

    private String principalUserName;

    public String idAsString() {
        return String.valueOf(getId());
    }
}