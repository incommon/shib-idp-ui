package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * This is a persistent entity abstraction encapsulating a collection of metadata resolver ids
 * for the purpose of maintaining an order of all persistent metadata resolvers which becomes significant during
 * generation of XML metadata for the resolvers.
 *
 * Maintaining this separate entity enables UI layer for example to explicitly manipulate ordering e.g. use REST
 * API to reorder resolvers, etc.
 *
 * @author Dmitriy Kopylenko
 */
@Entity
@EqualsAndHashCode
@NoArgsConstructor
@Getter
@Setter
@ToString
public class MetadataResolversPositionOrderContainer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @JsonIgnore
    protected Long id;

    @ElementCollection
    @CollectionTable(name="METADATA_RESOLVER_POSITION_ORDER", joinColumns=@JoinColumn(name="METADATA_RESOLVER_POSITION_ORDER_CONTAINER_ID"))
    @Column(name="METADATA_RESOLVER_RESOURCE_ID")
    @OrderColumn
    private List<String> resourceIds = new ArrayList<>();
}