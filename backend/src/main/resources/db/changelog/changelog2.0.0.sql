-- liquibase formatted sql


-- changeset liquibase:2.0.0.1 dbms:postgresql
-- preconditions onFail:MARK_RAN
-- precondition-sql-check expectedResult:1 SELECT count(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = N'users'
-- comment: /* we don't need to run this if the system is new */

ALTER TABLE description ALTER COLUMN description_value TYPE VARCHAR(1048576);
GO
ALTER TABLE description_aud ALTER COLUMN description_value TYPE VARCHAR(1048576);
GO
ALTER TABLE dynamic_registration_info ALTER COLUMN jwks TYPE VARCHAR(1048576);
GO
ALTER TABLE dynamic_registration_info_aud ALTER COLUMN jwks TYPE VARCHAR(1048576);
GO
ALTER TABLE shib_configuration_prop ALTER COLUMN description TYPE VARCHAR(1048576);
GO
ALTER TABLE shib_configuration_prop_aud ALTER COLUMN description TYPE VARCHAR(1048576);
GO
ALTER TABLE x509certificate ALTER COLUMN x509certificate_value TYPE VARCHAR(1048576);
GO
ALTER TABLE x509certificate_aud ALTER COLUMN x509certificate_value TYPE VARCHAR(1048576);
GO
ALTER TABLE xsany ALTER COLUMN text_context TYPE VARCHAR(1048576);
GO
ALTER TABLE xsany_aud ALTER COLUMN text_context TYPE VARCHAR(1048576);
GO

-- changeset liquibase:2.0.0.1 dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN
-- precondition-sql-check expectedResult:1 SELECT count(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = N'users'
-- comment: /* we don't need to run this if the system is new */
ALTER TABLE description MODIFY COLUMN description_value MEDIUMTEXT NULL;
GO
ALTER TABLE description_aud MODIFY COLUMN description_value MEDIUMTEXT NULL;
GO
ALTER TABLE dynamic_registration_info MODIFY COLUMN jwks MEDIUMTEXT NULL;
GO
ALTER TABLE dynamic_registration_info_aud MODIFY COLUMN jwks MEDIUMTEXT NULL;
GO
ALTER TABLE shib_configuration_prop MODIFY COLUMN description MEDIUMTEXT NULL;
GO
ALTER TABLE shib_configuration_prop_aud MODIFY COLUMN description MEDIUMTEXT NULL;
GO
ALTER TABLE x509certificate MODIFY COLUMN x509certificate_value MEDIUMTEXT NULL;
GO
ALTER TABLE x509certificate_aud MODIFY COLUMN x509certificate_value MEDIUMTEXT NULL;
GO
ALTER TABLE xsany MODIFY COLUMN text_context MEDIUMTEXT NULL;
GO
ALTER TABLE xsany_aud MODIFY COLUMN text_context MEDIUMTEXT NULL;
GO

-- changeset liquibase:2.0.0.1 dbms:mssql
-- preconditions onFail:MARK_RAN
-- precondition-sql-check expectedResult:1 SELECT count(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = N'users'
-- comment: /* we don't need to run this if the system is new */

ALTER TABLE description ALTER COLUMN description_value VARCHAR(max);
GO
ALTER TABLE description ALTER COLUMN description_value VARCHAR(max);
GO
ALTER TABLE description_aud ALTER COLUMN description_value VARCHAR(max);
GO
ALTER TABLE dynamic_registration_info ALTER COLUMN jwks VARCHAR(max);
GO
ALTER TABLE dynamic_registration_info_aud ALTER COLUMN jwks VARCHAR(max);
GO
ALTER TABLE shib_configuration_prop ALTER COLUMN description VARCHAR(max);
GO
ALTER TABLE shib_configuration_prop_aud ALTER COLUMN description VARCHAR(max);
GO
ALTER TABLE x509certificate ALTER COLUMN x509certificate_value VARCHAR(max);
GO
ALTER TABLE x509certificate_aud ALTER COLUMN x509certificate_value VARCHAR(max);
GO
ALTER TABLE xsany ALTER COLUMN text_context VARCHAR(max);
GO
ALTER TABLE xsany_aud ALTER COLUMN text_context VARCHAR(max);
GO