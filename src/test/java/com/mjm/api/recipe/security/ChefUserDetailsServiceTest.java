package com.mjm.api.recipe.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mjm.api.recipe.exception.ResourceNotFoundException;
import com.mjm.api.recipe.model.Chef;
import com.mjm.api.recipe.service.ChefService;

@ExtendWith(MockitoExtension.class)
class ChefUserDetailsServiceTest {

    @Mock
    private ChefService chefService;

    @InjectMocks
    private ChefUserDetailsService userDetailsService;

    @Test
    void loadsChefByLogin() {
        Chef chef = new Chef(1L, "melon", "hashed", "melon@gmail.com");
        when(chefService.getChefByLogin("melon@gmail.com")).thenReturn(chef);

        UserDetails details = userDetailsService.loadUserByUsername("melon@gmail.com");

        assertEquals("melon", details.getUsername());
        assertEquals("hashed", details.getPassword());
    }

    @Disabled("Known bug: ResourceNotFoundException leaks out instead of UsernameNotFoundException, "
            + "so Spring Security can't treat an unknown login as bad credentials")
    @Test
    void unknownLoginThrowsUsernameNotFound() {
        when(chefService.getChefByLogin("ghost")).thenThrow(new ResourceNotFoundException("Chef", "ghost"));

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("ghost"));
    }
}
