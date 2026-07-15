package com.son.inventario90.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService usuarios() {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin")
                        .password("$2a$12$FKdCVlf2TABQlxcA040ZSetQgD0FCcpBFv5bk74Z2iUjtElucwaWK")
                        .roles("ADMIN")
                        .build(),
                User.withUsername("consulta")
                        .password("$2a$12$oCanyDJzVROP9e.oTdaYV.ep.VUjUHrel/jZNIgdkouLCPJIib5L6")
                        .roles("USER")
                        .build());
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/productos/**", "/api/**", "/reportes/**")
                        .hasAnyRole("ADMIN", "USER")
                        .anyRequest().authenticated())
                .formLogin(formulario -> formulario.defaultSuccessUrl("/productos", true))
                .logout(salida -> salida.logoutSuccessUrl("/login?logout"));
        return http.build();
    }
}
