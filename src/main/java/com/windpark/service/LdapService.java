package com.windpark.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.stereotype.Service;

import javax.naming.directory.Attributes;
import java.util.ArrayList;
import java.util.List;

@Service
public class LdapService {

    @Value("${spring.ldap.urls}")
    private String ldapUrl;

    @Value("${spring.ldap.base}")
    private String ldapBase;

    @Value("${spring.ldap.username}")
    private String ldapUsername;

    @Value("${spring.ldap.password}")
    private String ldapPassword;

    public List<String> getUserGroups(String username) {
        try {
            LdapContextSource contextSource = new LdapContextSource();
            contextSource.setUrl(ldapUrl);
            contextSource.setBase(ldapBase);
            contextSource.setUserDn(ldapUsername);
            contextSource.setPassword(ldapPassword);
            contextSource.afterPropertiesSet();

            LdapTemplate ldapTemplate = new LdapTemplate(contextSource);
            
            return ldapTemplate.search(
                "ou=Users," + ldapBase,
                "(sAMAccountName=" + username + ")",
                (Attributes attrs) -> {
                    try {
                        if (attrs.get("memberOf") != null) {
                            return attrs.get("memberOf").getAll();
                        }
                        return new ArrayList<>();
                    } catch (Exception e) {
                        return new ArrayList<>();
                    }
                }
            ).stream()
                .filter(obj -> obj != null)
                .map(Object::toString)
                .toList();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public boolean isUserInGroup(String username, String groupDn) {
        List<String> groups = getUserGroups(username);
        return groups.stream().anyMatch(g -> g.contains(groupDn));
    }
}


