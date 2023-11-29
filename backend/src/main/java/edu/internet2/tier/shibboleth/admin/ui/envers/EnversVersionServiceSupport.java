package edu.internet2.tier.shibboleth.admin.ui.envers;

import edu.internet2.tier.shibboleth.admin.ui.domain.AbstractAuditable;
import edu.internet2.tier.shibboleth.admin.ui.domain.util.DateConverter;
import edu.internet2.tier.shibboleth.admin.ui.domain.versioning.Version;
import edu.internet2.tier.shibboleth.admin.ui.repository.EntityDescriptorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Temporal;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

/**
 * Encapsulates common functionality interfacing with Envers AuditReader low level API
 * to query for revisions of various persistent entities.
 */
public class EnversVersionServiceSupport {
    private final EntityDescriptorRepository repository;
    private EntityManager entityManager;

    public EnversVersionServiceSupport(EntityManager entityManager, EntityDescriptorRepository repository) {
        this.entityManager = entityManager;
        this.repository = repository;
    }

    public List<Version> findVersionsForPersistentEntity(String resourceId, Class<?> entityClass) {
        List revs = AuditReaderFactory.get(entityManager).createQuery()
                .forRevisionsOfEntity(entityClass, false, false)
                .add(AuditEntity.property("resourceId").eq(resourceId))
                .getResultList();

        Object listOfVersions = revs.stream()
                .map(it -> {
                    return new Version(((PrincipalAwareRevisionEntity) ((Object[]) it)[1]).idAsString(),
                            ((AbstractAuditable) ((Object[]) it)[0]).getModifiedBy(),
                            ((AbstractAuditable) ((Object[]) it)[0]).modifiedDateAsZonedDateTime());
                })
                .sorted(comparing(Version::getDate))
                .collect(toList());

        return (List<Version>) listOfVersions;
    }

    public List<Version> findVersionsForPersistentEntityDescriptor(String resourceId) {
        Object listOfVersions = repository.findEntityDescriptorVersions(resourceId).stream()
                        .map(it -> {
                            return new Version(it.get("REV").toString(), it.get("MODIFIED_BY").toString(), DateConverter.toZonedDateTime(((Timestamp) it.get("MODIFIED_DATE")).toLocalDateTime()) );
                        })
                        .sorted(comparing(Version::getDate))
                        .collect(toList());

        return (List<Version>) listOfVersions;
    }

    public Object findSpecificVersionOfPersistentEntity(String resourceId, String versionId, Class<?> entityClass) {
        try {
            AbstractAuditable abstractAuditable =
                    (AbstractAuditable) AuditReaderFactory.get(entityManager).createQuery()
                    .forEntitiesAtRevision(entityClass, Integer.valueOf(versionId))
                    .add(AuditEntity.property("resourceId").eq(resourceId))
                    .add(AuditEntity.revisionNumber().eq(Integer.valueOf(versionId)))
                    .getSingleResult();
            if(isCurrentRevision(resourceId, versionId, entityClass)) {
                abstractAuditable.markAsCurrent();
            }
            return abstractAuditable;
        } catch (NoResultException e) {
            return null;
        }
    }

    private boolean isCurrentRevision(String resourceId, String versionId, Class<?> entityClass) {
        Number revision = (Number) AuditReaderFactory
                .get(entityManager)
                .createQuery()
                .forRevisionsOfEntity(entityClass, false, false)
                .addProjection(AuditEntity.revisionNumber().max())
                .add(AuditEntity.property("resourceId").eq(resourceId))
                .getSingleResult();

        return Integer.valueOf(versionId) == revision.intValue();
    }
}