package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidRequestException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerUser(UserCreateDto userDto) {
        try {
            if (userDto == null || userDto.getUsername() == null || userDto.getPassword() == null) {
                throw new InvalidRequestException("Имя пользователя и пароль обязательны");
            }

            if (userRepository.findByUsername(userDto.getUsername()).isPresent()) {
                throw new UserAlreadyExistsException("Пользователь уже существует");
            }

            User user = new User();
            user.setUsername(userDto.getUsername());
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            user.setRoles(userDto.getRoles());

            userRepository.save(user);
            return "Пользователь успешно зарегистрирован";

        } catch (Exception e) {
            logger.error("Ошибка при регистрации пользователя: {}", e.getMessage(), e);
            throw e;
        }
    }


    public String deleteUser(Long id) {
        try {


            User user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

            userRepository.delete(user);
            return "Пользователь удалён";

        } catch (Exception e) {
            logger.error("Ошибка при удалении пользователя: {}", e.getMessage(), e);
            throw e;
        }
    }

    public String updateUser(UserDto userDto) {
        try {
            if (userDto == null || userDto.getId() == null) {
                throw new InvalidRequestException("ID пользователя обязателен для обновления");
            }

            User user = userRepository.findById(userDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

            if (userDto.getUsername() != null)
                user.setUsername(userDto.getUsername());

            if (userDto.getPassword() != null)
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));

            if (userDto.getRoles() != null)
                user.setRoles(userDto.getRoles());

            userRepository.save(user);
            return "Пользователь обновлён";

        } catch (Exception e) {
            logger.error("Ошибка при обновлении пользователя: {}", e.getMessage(), e);
            throw e;
        }
    }

    public UserDto getUser(UserDto userDto) {
        try {
            if (userDto == null || userDto.getId() == null) {
                throw new InvalidRequestException("ID пользователя обязателен");
            }

            User user = userRepository.findById(userDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

            UserDto dto = new UserDto();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setRoles(user.getRoles());

            return dto;

        } catch (Exception e) {
            logger.error("Ошибка при получении данных пользователя: {}", e.getMessage(), e);
            throw e;
        }
    }
}
