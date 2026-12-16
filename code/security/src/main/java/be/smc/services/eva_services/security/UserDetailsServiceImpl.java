package be.smc.services.eva_services.security;


import be.smc.services.eva_services.domain.repositories.EvaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EvaUserRepository repository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Essayer de trouver l'utilisateur par nom d'utilisateur
        return repository.findByUsername(username)
                .orElseGet(() -> {
                    // Si non trouvé, essayer de trouver par email
                    return repository.findByEmail(username)
                            .orElseThrow(() -> new UsernameNotFoundException(
                                    "Utilisateur non trouvé avec le nom d'utilisateur ou l'email : " + username));
                });
    }
}