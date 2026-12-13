package cat.projectefinal.nereidas.security;

import cat.projectefinal.nereidas.entity.AppUser;
import cat.projectefinal.nereidas.repository.AppUserRepository;
import jakarta.annotation.Nonnull;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailService implements UserDetailsService {
    private final AppUserRepository appUserRepository;

    public CustomUserDetailService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    @Nonnull
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser userReturn = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found"));

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_"+ userReturn.getRole().name());

        return new User(
                userReturn.getUsername(),
                userReturn.getPasswordHash(),
                Collections.singletonList(authority));
    }
}
