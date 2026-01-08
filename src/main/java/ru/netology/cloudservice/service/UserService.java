package ru.netology.cloudservice.service;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.netology.cloudservice.exception.UnauthorizedException;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.repository.UserRepository;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {
    // Logger лучше использовать статический и final, если это возможно, для производительности
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Используем orElseThrow для извлечения пользователя или выбрасывания исключения
        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("User '{}' not found during authentication", username);
                    return new UsernameNotFoundException("User not found with username: " + username);
                });
    }

    public User findByUsername(String username) {

        return userRepository.findByUsername(username)
                .orElse(null);
    }
}