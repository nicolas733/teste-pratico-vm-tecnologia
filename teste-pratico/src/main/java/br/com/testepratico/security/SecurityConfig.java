package br.com.testepratico.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
      Bean para codificação de senhas usando BCrypt.

      @return Um objeto BCryptPasswordEncoder para ser usado na codificação de senhas.
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configura a cadeia de filtros de segurança do Spring Security.
     *
     * CSRF desabilitado para permitir testes de POST via ferramentas como APIDog ou Postman.
     * Autorização de requisições para permitir todas as requisições sem autenticação.
     *
     * @param http Objeto HttpSecurity para configurar regras de segurança.
     * @return SecurityFilterChain com as configurações aplicadas.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())  // desabilita CSRF para testar POST
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()); // permite todas as requisições
        return http.build();
    }
}
