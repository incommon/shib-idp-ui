package edu.internet2.tier.shibboleth.admin.ui.repository;

import edu.internet2.tier.shibboleth.admin.ui.domain.AttributeBundle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository to manage {@link edu.internet2.tier.shibboleth.admin.ui.domain.AttributeBundle} instances.
 */
public interface AttributeBundleRepository extends JpaRepository<AttributeBundle, String> {
    List<AttributeBundle> findAll();

    Optional<AttributeBundle> findByResourceId(String resourceId);

    AttributeBundle save(AttributeBundle target);

    @Query(value = "INSERT INTO attribute_bundle_definition_attribute_names SELECT * FROM attribute_bundle_definition_attributes", nativeQuery = true)
    @Modifying
    @Transactional
    void migrateData();

    @Query(value = "DELETE FROM attribute_bundle_definition_attributes", nativeQuery = true)
    @Modifying
    @Transactional
    void clearMigratedValues();
}