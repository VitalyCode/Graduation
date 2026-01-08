package ru.netology.cloudService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.repository.UserRepository;
import ru.netology.cloudservice.service.UserService;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private String existingUsername;
    private String nonExistingUsername;
    private User testUser;

    @BeforeEach
    void setUp() {
        existingUsername = "testuser";
        nonExistingUsername = "nonexistent";
        testUser = new User();
        testUser.setUsername(existingUsername);
        testUser.setPassword("encodedPassword"); // Должен быть задан
    }

    @Test // Аннотация из JUnit 5
    public void loadUserByUsername_userExists_returnsUserDetails() {
        when(userRepository.findByUsername(existingUsername)).thenReturn(Optional.of(testUser));

        UserDetails userDetails = userService.loadUserByUsername(existingUsername);

        assertNotNull(userDetails);
        assertEquals(existingUsername, userDetails.getUsername());
        assertEquals(testUser.getPassword(), userDetails.getPassword());
        verify(userRepository, times(1)).findByUsername(existingUsername);
    }

    @Test
    public void loadUserByUsername_userNotFound_throwsUsernameNotFoundException() {

        when(userRepository.findByUsername(nonExistingUsername)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->

                userService.loadUserByUsername(nonExistingUsername)
        );

        verify(userRepository, times(1)).findByUsername(nonExistingUsername);
    }

    @Test
    public void findByUsername_userExists_returnsUser() {

        when(userRepository.findByUsername(existingUsername)).thenReturn(Optional.of(testUser));

        User foundUser = userService.findByUsername(existingUsername);

        assertNotNull(foundUser);

        assertEquals(existingUsername, foundUser.getUsername());

        verify(userRepository, times(1)).findByUsername(existingUsername);
    }

    @Test
    public void findByUsername_userNotFound_throwsUsernameNotFoundException() {

        when(userRepository.findByUsername(nonExistingUsername)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->

                userService.findByUsername(nonExistingUsername)
        );

        verify(userRepository, times(1)).findByUsername(nonExistingUsername);
    }
}
