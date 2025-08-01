package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidRequestException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Тест успешной регистрации нового пользователя
    @Test
    void registerUser_Success() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("user1");
        dto.setPassword("pass");
        dto.setRole(Role.USER.toString());

        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");

        String result = userService.registerUser(dto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getUsername()).isEqualTo("user1");
        assertThat(savedUser.getPassword()).isEqualTo("encodedPass");
        assertThat(savedUser.getRoles()).containsExactlyInAnyOrder(Role.USER);

        assertThat(result).isEqualTo("Пользователь успешно зарегистрирован");
    }

    // Тест регистрации с null dto
    @Test
    void registerUser_NullDto_Throws() {
        assertThatThrownBy(() -> userService.registerUser(null))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Имя пользователя и пароль обязательны");
    }

    // Тест регистрации, если пользователь уже существует
    @Test
    void registerUser_UserAlreadyExists_Throws() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("user1");
        dto.setPassword("pass");

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.registerUser(dto))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("Пользователь уже существует");
    }

    // Тест успешного удаления пользователя
    @Test
    void deleteUser_Success() {
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String result = userService.deleteUser(1L);

        verify(userRepository).delete(user);
        assertThat(result).isEqualTo("Пользователь удалён");
    }

    // Тест удаления несуществующего пользователя
    @Test
    void deleteUser_NotFound_Throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Пользователь не найден");
    }

    // Тест успешного обновления пользователя
    @Test
    void updateUser_Success() {
        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setUsername("newUser");
        dto.setPassword("newPass");
        dto.setRoles(Set.of(Role.USER));

        User user = new User();
        user.setId(1L);
        user.setUsername("oldUser");
        user.setRoles(Set.of(Role.USER));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        String result = userService.updateUser(dto);

        verify(userRepository).save(user);
        assertThat(user.getUsername()).isEqualTo("newUser");
        assertThat(user.getPassword()).isEqualTo("encodedNewPass");
        assertThat(user.getRoles()).containsExactlyInAnyOrder(Role.USER);

        assertThat(result).isEqualTo("Пользователь обновлён");
    }

    // Тест обновления с null dto
    @Test
    void updateUser_NullDto_Throws() {
        assertThatThrownBy(() -> userService.updateUser(null))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("ID пользователя обязателен для обновления");
    }

    // Тест обновления с null id
    @Test
    void updateUser_NullId_Throws() {
        UserDto dto = new UserDto();
        dto.setId(null);

        assertThatThrownBy(() -> userService.updateUser(dto))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("ID пользователя обязателен для обновления");
    }

    // Тест обновления несуществующего пользователя
    @Test
    void updateUser_UserNotFound_Throws() {
        UserDto dto = new UserDto();
        dto.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Пользователь не найден");
    }

    // Тест успешного получения пользователя
    @Test
    void getUser_Success() {
        UserDto inputDto = new UserDto();
        inputDto.setId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("user1");
        user.setRoles(Set.of(Role.USER));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.getUser(inputDto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("user1");
        assertThat(result.getRoles()).containsExactlyInAnyOrder(Role.USER);
    }

    // Тест getUser с null dto
    @Test
    void getUser_NullDto_Throws() {
        assertThatThrownBy(() -> userService.getUser(null))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("ID пользователя обязателен");
    }

    // Тест getUser с null id
    @Test
    void getUser_NullId_Throws() {
        UserDto dto = new UserDto();
        dto.setId(null);

        assertThatThrownBy(() -> userService.getUser(dto))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("ID пользователя обязателен");
    }

    // Тест getUser с несуществующим пользователем
    @Test
    void getUser_UserNotFound_Throws() {
        UserDto dto = new UserDto();
        dto.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Пользователь не найден");
    }
}
