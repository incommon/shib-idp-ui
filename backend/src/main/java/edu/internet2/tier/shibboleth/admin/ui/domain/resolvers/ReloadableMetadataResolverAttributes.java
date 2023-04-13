package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers;

import jakarta.persistence.Column;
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
public class ReloadableMetadataResolverAttributes {

    private String parserPoolRef;

    private String taskTimerRef;

    private String minRefreshDelay;

    private String maxRefreshDelay;

    @Column(precision=2)
    private Float refreshDelayFactor;

    private String indexesRef;

    private Boolean resolveViaPredicatesOnly;

    private String expirationWarningThreshold;

}