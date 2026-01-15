package com.windpark.security;

import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Component
public class CustomUserDetailsContextMapper extends LdapUserDetailsMapper {

    @Override
    public UserDetails mapUserFromContext(DirContextOperations ctx, 
                                          String username, 
                                          Collection<? extends GrantedAuthority> authorities) {
        
        Set<GrantedAuthority> mappedAuthorities = new HashSet<>();
        
        // Standardrollen hinzufügen
        mappedAuthorities.addAll(authorities);
        
        // Gruppenbasierte Rollen aus AD
        String[] memberOf = ctx.getStringAttributes("memberOf");
        if (memberOf != null) {
            for (String group : memberOf) {
                if (group.contains("WindparkAdmins")) {
                    mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_WINDPARK_ADMIN"));
                }
                if (group.contains("WindparkUsers")) {
                    mappedAuthorities.add(new SimpleGrantedAuthority("ROLE_WINDPARK_USER"));
                }
            }
        }
        
        return super.mapUserFromContext(ctx, username, mappedAuthorities);
    }
}


