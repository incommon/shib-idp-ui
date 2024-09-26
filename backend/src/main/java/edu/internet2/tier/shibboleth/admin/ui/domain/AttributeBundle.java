package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity(name = "attribute_bundle_definition")
@Data
public class AttributeBundle {
    @Column(name="attribute_names", nullable = false)
    @ElementCollection
    Set<String> attributeNames = new HashSet<>();

    @Column(name = "name", nullable = true)
    String name;

    @Id
    @Column(name = "resource_id", nullable = false)
    String resourceId = UUID.randomUUID().toString();
}