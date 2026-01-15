package com.windpark.Active_Directory.repository;

import org.springframework.data.ldap.repository.LdapRepository;
import org.springframework.stereotype.Repository;
import com.windpark.Active_Directory.entry.GroupEntry;

import java.util.Optional;

@Repository
public interface GroupRepository extends LdapRepository<GroupEntry> {
    Optional<GroupEntry> findByCn(String cn);
}
