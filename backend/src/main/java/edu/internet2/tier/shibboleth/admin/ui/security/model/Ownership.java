package edu.internet2.tier.shibboleth.admin.ui.security.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "ownership")
@Data
@NoArgsConstructor
public class Ownership {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    protected Long id;

    private String ownedId;
    private String ownedType;
    private String ownerId;
    private String ownerType;

    public Ownership(Owner owner, Ownable ownedObject) {
        ownerId = owner.getOwnerId();
        ownerType = owner.getOwnerType().name();

        ownedId = ownedObject.getObjectId();
        ownedType = ownedObject.getOwnableType().name();
    }
}