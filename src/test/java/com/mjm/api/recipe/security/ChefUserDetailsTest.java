package com.mjm.api.recipe.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import com.mjm.api.recipe.model.Chef;

class ChefUserDetailsTest {

    @Test
    void exposesChefCredentialsAndChefRole() {
        Chef chef = new Chef(1L, "melon", "hashed", "melon@gmail.com");

        ChefUserDetails details = new ChefUserDetails(chef);

        assertEquals("melon", details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertEquals("melon@gmail.com", details.getEmail());
        assertEquals(List.of("ROLE_CHEF"),
                details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @Test
    void accountIsAlwaysActive() {
        ChefUserDetails details = new ChefUserDetails(new Chef());

        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
        assertTrue(details.isEnabled());
    }
}
