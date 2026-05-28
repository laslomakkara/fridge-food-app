package ru.rutmiit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.rutmiit.models.entities.User;
import ru.rutmiit.models.enums.UserRoles;
import ru.rutmiit.repositories.UserRepository;

@Slf4j
@Component
public class Init implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultPassword;

    public Init(UserRepository userRepository,
                PasswordEncoder passwordEncoder,
                @Value("${app.default.password}") String defaultPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultPassword = defaultPassword;
        log.info("Init компонент инициализирован");
    }

    @Override
    public void run(String... args) {
        log.info("Запуск инициализации начальных данных");
        initUsers();
        log.info("Инициализация начальных данных завершена");
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            log.info("Создание пользователей по умолчанию...");

            User admin = new User(
                    "admin@example.com",
                    passwordEncoder.encode(defaultPassword),
                    "Admin User"   // ← минимум 5 символов
            );
            admin.setRole(UserRoles.ADMIN);
            userRepository.save(admin);
            log.info("Создан администратор: admin@example.com");

            User user = new User(
                    "user@example.com",
                    passwordEncoder.encode(defaultPassword),
                    "Regular User"  // ← минимум 5 символов
            );
            user.setRole(UserRoles.USER);
            userRepository.save(user);
            log.info("Создан пользователь: user@example.com");

            log.info("Пользователи по умолчанию созданы");
        } else {
            log.debug("Пользователи уже существуют, пропуск инициализации");
        }
    }
}