package edu.internet2.tier.shibboleth.admin.ui.domain.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class DateConverter {
    public static ZonedDateTime toZonedDateTime(LocalDateTime localDateTime) {
        return localDateTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .atOffset(ZoneOffset.UTC)
                        .toZonedDateTime()
                        .truncatedTo(ChronoUnit.MILLIS);
    }
}