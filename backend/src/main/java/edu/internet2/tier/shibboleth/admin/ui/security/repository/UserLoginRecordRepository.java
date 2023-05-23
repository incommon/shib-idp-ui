package edu.internet2.tier.shibboleth.admin.ui.security.repository;

import edu.internet2.tier.shibboleth.admin.ui.security.model.UserLoginRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.Optional;

public interface UserLoginRecordRepository extends JpaRepository<UserLoginRecord, Long> {
    Optional<UserLoginRecord> findByUsernameAndLogin(String username, String formattedDate);

    @Query(value = "SELECT count(*) FROM UserLoginRecord ulr WHERE ulr.loginDate >= :sinceDate")
    int countLoginsSince(@Param("sinceDate") Date sinceDate);
}