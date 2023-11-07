package edu.internet2.tier.shibboleth.admin.ui.security.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity(name = "approvers")
public class Approvers {
    @Id
    @Column(name = "resource_id")
    @JsonIgnore
    private String resourceId = UUID.randomUUID().toString();

    @ManyToMany
    @JsonIgnore
    private List<Group> approverGroups = new ArrayList<>();

    @Transient
    private List<String> approverGroupIds = new ArrayList<>();

    public List<String> getApproverGroupIds() {
        if (approverGroupIds.isEmpty()) {
            approverGroups.forEach(group -> approverGroupIds.add(group.getResourceId()));
        }
        return approverGroupIds;
    }

    public void setApproverGroups(List<Group> appGroups) {
        this.approverGroups = appGroups;
    }
}