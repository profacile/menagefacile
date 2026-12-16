package be.smc.services.eva_services.rest.service;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;


import be.smc.services.eva_services.domain.repositories.EvaClientRepository;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.EvaUserRepository;
import be.smc.services.eva_services.rest.dtos.requests.LoginRequest;
import be.smc.services.eva_services.rest.dtos.requests.UserRegistrationRequest;
import be.smc.services.eva_services.rest.dtos.responses.AuthResponse;
import be.smc.services.eva_services.security.JwtTokenProvider;
import be.smc.services.eva_services.security.exceptions.ResourceNotFoundException;
import be.smc.services.eva_services.security.exceptions.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl {

    private final EvaUserRepository userRepository;
    private final EvaClientRepository clientRepository;
    private final EvaProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse registerClient(UserRegistrationRequest request) {
        validateUserRegistration(request);

        // Créer l'utilisateur
        EvaUser evaUser = createUser(request, UserRole.CLIENT);

        // Créer le profil client
        EvaClient client = new EvaClient();
        client.setEvaUser(evaUser);
        client.setAddress(request.getAddress());
        client.setPreferences(new HashMap<>());
        
        clientRepository.save(client);

        // Générer le token d'authentification
        String token = tokenProvider.generateToken(evaUser);
        
        return AuthResponse.builder()
                .token(token)
                .userId(evaUser.getId())
                .username(evaUser.getUsername())
                .email(evaUser.getEmail())
                .role(evaUser.getRole())
                .build();
    }

    @Transactional
    public AuthResponse registerProvider(UserRegistrationRequest request) {
        validateUserRegistration(request);

        // Créer l'utilisateur
        EvaUser evaUser = createUser(request, UserRole.PROVIDER);

        // Créer le profil prestataire
        EvaProvider provider = new EvaProvider();
        provider.setEvaUser(evaUser);
        provider.setBio(request.getBio());
        provider.setServiceZone(new HashMap<>());
        provider.setVerified(false);
        
        providerRepository.save(provider);

        // Générer le token d'authentification
        String token = tokenProvider.generateToken(evaUser);

        return AuthResponse.builder()
                .token(token)
                .userId(evaUser.getId())
                .username(evaUser.getUsername())
                .email(evaUser.getEmail())
                .role(evaUser.getRole())
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            // Authentifier l'utilisateur
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Mettre à jour le contexte de sécurité
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Récupérer l'utilisateur
            EvaUser evaUser = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

            // Générer le token
            String token = tokenProvider.generateToken(evaUser);

            return AuthResponse.builder()
                    .token(token)
                    .userId(evaUser.getId())
                    .username(evaUser.getUsername())
                    .email(evaUser.getEmail())
                    .role(evaUser.getRole())
                    .build();

        } catch (AuthenticationException e) {
            throw new UnauthorizedException("Identifiants invalides");
        }
    }

    private void validateUserRegistration(UserRegistrationRequest request) {
        // Vérifier si le nom d'utilisateur est déjà pris
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé");
        }

        // Vérifier si l'email est déjà pris
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
    }

    private EvaUser createUser(UserRegistrationRequest request, UserRole role) {
        EvaUser evaUser = new EvaUser();
        evaUser.setUsername(request.getUsername());
        evaUser.setEmail(request.getEmail());
        evaUser.setPassword(passwordEncoder.encode(request.getPassword()));
        evaUser.setPhoneNumber(request.getPhoneNumber());
        evaUser.setFirstName(request.getFirstName());
        evaUser.setLastName(request.getLastName());
        evaUser.setProfilePicture(request.getProfilePicture());
        evaUser.setActive(true);
        evaUser.setRole(role);

        return userRepository.save(evaUser);
    }

    @Transactional(readOnly = true)
    public EvaUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
    }
}