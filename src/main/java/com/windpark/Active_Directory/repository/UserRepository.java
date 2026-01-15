package com.windpark.Active_Directory.repository;

import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;
import com.windpark.Active_Directory.entry.UserEntry;

import java.util.Optional;

@Repository
public interface UserRepository extends LdapRepository<UserEntry> {
    Optional<UserEntry> findByCn(String cn);
    Optional<UserEntry> findBySn(String sn);
    Optional<UserEntry> findByMail(String email);
    Optional<UserEntry> findBysAMAccountName(String sAMAccountName);
    /*
    BUG: findAll() nicht nutzen, da das base-Attribute in der @Entry Annotation nicht beachtet wird und damit immer alle Nutzer auflistet werden:
    https://github.com/spring-projects/spring-data-ldap/issues/446
    Stattdessen sollte findAll(LdapQuery ldapQuery) genutzt werden
     */
}
