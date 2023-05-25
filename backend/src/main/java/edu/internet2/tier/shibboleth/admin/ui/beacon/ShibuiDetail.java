package edu.internet2.tier.shibboleth.admin.ui.beacon;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ShibuiDetail {
    private List<String> authMechanisms;
    private int numberOfMetadataSources;
    private int numberOfMetadataProviders;
    private int numberOfFilters;
    private int dailyLogins;
    private int numberOfGroups;
    private int numberOfRoles;
    private String installationID;
}