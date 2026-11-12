package com.mjm.api.recipe.security;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.mjm.api.recipe.model.Chef;
import com.mjm.api.recipe.service.ChefService;

@Service 
public class ChefUserDetailsService implements UserDetailsService {

    private final ChefService chefService;
    public ChefUserDetailsService(ChefService chefService) {
        this.chefService = chefService;
    }

    @Override
    // TODO: Update this function to use a regex to determine if user is using email or username to login
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
         Chef chef = chefService.getChefByLogin(login);

        return new ChefUserDetails(chef);
    }
}