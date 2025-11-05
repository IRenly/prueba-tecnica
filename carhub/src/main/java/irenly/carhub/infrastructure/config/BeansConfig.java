package irenly.carhub.infrastructure.config;

import irenly.carhub.application.service.AdminService;
import irenly.carhub.application.service.AuthService;
import irenly.carhub.application.service.CarsService;
import irenly.carhub.application.service.ProfileService;
import irenly.carhub.domain.ports.out.CarRepositoryPort;
import irenly.carhub.domain.ports.out.PasswordHasherPort;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.domain.ports.out.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BeansConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public PasswordHasherPort passwordHasherPort(PasswordEncoder encoder) {
        return new PasswordHasherPort() {
            public String hash(String rawPassword) { return encoder.encode(rawPassword); }
            public boolean matches(String rawPassword, String hashed) { return encoder.matches(rawPassword, hashed); }
        };
    }


}


