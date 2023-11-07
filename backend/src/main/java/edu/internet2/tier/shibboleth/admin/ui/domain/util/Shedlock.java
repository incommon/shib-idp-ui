package edu.internet2.tier.shibboleth.admin.ui.domain.util;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.Date;

/**
 * Generally speaking, this isn't used, but is here to ensure that the table gets created cleanly regardless of DB type
 */
@Entity
public class Shedlock {
    @Id
    String name;

    Date lockUntil;

    Date lockedAt;

    String locked_by;
}