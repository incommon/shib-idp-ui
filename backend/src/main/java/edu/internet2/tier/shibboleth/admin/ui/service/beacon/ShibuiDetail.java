package edu.internet2.tier.shibboleth.admin.ui.service.beacon;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ShibuiDetail {
    private List<String> authMechanisms;
    private String db;
    private int numberOfMetadataSources;
    private int numberOfMetadataProviders;
    private int numberOfFilters;
    private int dailyLogins;
    private int dailyUniqueUserLogins;
    private int numberOfGroups;
    private int numberOfRoles;
    private String installationID;
}