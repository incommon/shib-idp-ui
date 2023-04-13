package edu.internet2.tier.shibboleth.admin.ui.domain;

import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import org.hibernate.envers.Audited;

import javax.annotation.Nullable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@EqualsAndHashCode(callSuper = true)
@Audited
public class XSDateTime extends AbstractXMLObject implements org.opensaml.core.xml.schema.XSDateTime {

    private LocalDateTime xsDateTime;

    @Nullable
    @Override
    public Instant getValue() {
        return this.xsDateTime.toInstant(ZoneOffset.UTC);
    }

    @Override
    public void setValue(@Nullable Instant instant) {
        this.xsDateTime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}