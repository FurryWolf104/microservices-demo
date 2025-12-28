package org.example.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.example.dto.UserRequest;
import org.example.dto.UserResponse;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.repository.UserRepository;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервисный слой с бизнес-логикой.
 *
 * Аннотация @Service:
 * 1. Помечает класс как Spring Bean (компонент бизнес-логики)
 * 2. Позволяет автоматическое обнаружение через @ComponentScan
 * 3. Позволяет внедрение зависимостей через @Autowired
 *
 * Аннотация @Transactional:
 * - Управляет транзакциями на уровне методов
 * - Все методы выполняются в транзакции
 * - При ошибке происходит автоматический rollback
 */
@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    private final CircuitBreakerFactory circuitBreakerFactory;

    /**
     * Конструктор для внедрения зависимостей.
     * Аннотация @Autowired не обязательна для одного конструктора в Spring 4.3+,
     * но мы явно указываем её для ясности.
     */
    @Autowired
    public UserService(UserRepository userRepository, UserMapper userMapper, CircuitBreakerFactory circuitBreakerFactory) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.circuitBreakerFactory =circuitBreakerFactory;
    }

    // CREATE
    @CircuitBreaker(name = "userService", fallbackMethod = "createUserFallback")
    public EntityModel<UserResponse> createUser(UserRequest request) {
        validateEmailUniqueness(request.getEmail());

        User user = userMapper.toEntity(request);
        User savedUser = userRepository.save(user);

        return userMapper.toEntityModel(savedUser);
    }


    // READ
    @Transactional(readOnly = true)
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public EntityModel<UserResponse> getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с ID " + id + " не найден"));

        return userMapper.toEntityModel(user);
    }

    @Transactional(readOnly = true)
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public CollectionModel<EntityModel<UserResponse>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return userMapper.toCollectionModel(users);
    }

    @Transactional(readOnly = true)
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public EntityModel<UserResponse> getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с email " + email + " не найден"));

        return userMapper.toEntityModel(user);
    }

    // UPDATE
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public EntityModel<UserResponse> updateUser(Long id, UserRequest request) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Пользователь с ID " + id + " не найден");
        }

        User existingUser = userRepository.findById(id).get();
        if (!existingUser.getEmail().equals(request.getEmail())) {
            validateEmailUniqueness(request.getEmail());
        }

        User userToUpdate = userMapper.toEntity(request, id);
        User updatedUser = userRepository.save(userToUpdate);

        return userMapper.toEntityModel(updatedUser);
    }

    // DELETE
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public void deleteUser(Long id) {
        // 1. Проверяем существование
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Пользователь с ID " + id + " не найден");
        }

        // 2. Удаляем (deleteById ничего не возвращает)
        userRepository.deleteById(id);
    }

    // UTILITY
    @Transactional(readOnly = true)
    public boolean userExists(Long id) {
        return userRepository.existsById(id);
    }

    private void validateEmailUniqueness(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new UserNotFoundException("Пользователь с email " + email + " уже существует");
        }
    }
    // Метод для создания объекта User (оставляем для обратной совместимости с тестами)
    public User createUserObject(String name, String email, Integer age) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        user.setCreatedAt(java.time.LocalDateTime.now());
        return user;
    }

    // FALLBACK МЕТОДЫ

    private EntityModel<UserResponse> createUserFallback(UserRequest request, Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for createUser: " + t.getMessage());

        UserResponse response = new UserResponse(
                null,
                "User creation service temporarily unavailable",
                request.getEmail(),
                request.getAge(),
                null
        );

        return EntityModel.of(response);
    }

    private EntityModel<UserResponse> getUserByIdFallback(Long id, Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for getUserById with id: " + id + ", error: " + t.getMessage());

        UserResponse response = new UserResponse(
                id,
                "Service Temporarily Unavailable",
                "N/A",
                null,
                null
        );

        return EntityModel.of(response);
    }

    private CollectionModel<EntityModel<UserResponse>> getAllUsersFallback(Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for getAllUsers: " + t.getMessage());

        // Возвращаем пустой список
        return userMapper.toCollectionModel(List.of());
    }

    private EntityModel<UserResponse> getUserByEmailFallback(String email, Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for getUserByEmail with email: " + email + ", error: " + t.getMessage());

        UserResponse response = new UserResponse(
                null,
                "Service Temporarily Unavailable",
                email,
                null,
                null
        );

        return EntityModel.of(response);
    }

    private EntityModel<UserResponse> updateUserFallback(Long id, UserRequest request, Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for updateUser with id: " + id + ", error: " + t.getMessage());

        UserResponse response = new UserResponse(
                id,
                "Update service temporarily unavailable",
                request.getEmail(),
                request.getAge(),
                null
        );

        return EntityModel.of(response);
    }

    private void deleteUserFallback(Long id, Throwable t) {
        System.err.println("[Circuit Breaker] Fallback for deleteUser with id: " + id + ", error: " + t.getMessage());
        // Можно залогировать попытку удаления для последующей обработки
    }



}