package edu.internet2.tier.shibboleth.admin.ui.domain.shib.properties;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
import org.hibernate.envers.Audited;

@Entity(name = "shib_property_setting")
@Audited
@Data
@JsonSerialize(using = ShibPropertySettingJacksonSerializer.class)
public class ShibPropertySetting {
    @Id
    @GeneratedValue
    private int resourceId;

    @Column
    private String configFile;

    @Column
    private String propertyName;

    @Column
    private String propertyValue;

    @Column
    private String category;

    @Column
    private String displayType;

}