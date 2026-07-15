package com.son.inventario.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final String HASH_ADMIN =
            "$2a$12$FKdCVlf2TABQlxcA040ZSetQgD0FCcpBFv5bk74Z2iUjtElucwaWK";
    private static final String HASH_CONSULTA =
            "$2a$12$oCanyDJzVROP9e.oTdaYV.ep.VUjUHrel/jZNIgdkouLCPJIib5L6";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails administrador = User.withUsername("admin")
                .password(HASH_ADMIN)
                .roles("ADMIN")
                .build();

        UserDetails consulta = User.withUsername("consulta")
                .password(HASH_CONSULTA)
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(administrador, consulta);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(
                                "/login",
                                "/acceso-denegado",
                                "/error",
                                "/error/**",
                                "/css/**",
                                "/js/**",
                                "/images/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/productos/guardar",
                                "/productos/actualizar/**",
                                "/productos/eliminar/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                "/productos/nuevo",
                                "/productos/editar/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                "/",
                                "/productos/**",
                                "/api/**",
                                "/reportes/**")
                        .hasAnyRole("ADMIN", "USER")
                        .anyRequest()
                        .authenticated())
                .formLogin(formulario -> formulario
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(salida -> salida
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .exceptionHandling(excepcion -> excepcion
                        .accessDeniedPage("/acceso-denegado"));

        return http.build();
    }
}
