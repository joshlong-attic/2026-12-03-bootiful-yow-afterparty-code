package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationManagerFactories;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import javax.sql.DataSource;

//@EnableMultiFactorAuthentication(authorities = {

/// /        FactorGrantedAuthority.PASSWORD_AUTHORITY,
/// /        FactorGrantedAuthority.OTT_AUTHORITY
//})
@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }


    // posession
    // inherence
    // knowledge

    @Bean
    Customizer<HttpSecurity> securityCustomizer() {
        var amf = AuthorizationManagerFactories
                .multiFactor()
                .requireFactors(FactorGrantedAuthority.OTT_AUTHORITY, FactorGrantedAuthority.PASSWORD_AUTHORITY)
                .build();
        return security -> security
                .oauth2AuthorizationServer(a -> a.oidc(Customizer.withDefaults()))
                .authorizeHttpRequests(a -> a.requestMatchers("/admin")
                        .access(amf.hasRole("ADMIN")))
                .webAuthn(i -> i
                        .rpId("localhost")
                        .allowedOrigins("http://localhost:8080")
                        .rpName("bootifulyow")
                )
                .oneTimeTokenLogin(c -> c.tokenGenerationSuccessHandler((request, response, oneTimeToken) -> {

                    response.getWriter().println("you've got console mail!");
                    response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);

                    var message = "hey, " + oneTimeToken.getUsername() + ", please click on this link " +
                            "http://localhost:8080/login/ott?token=" + oneTimeToken.getTokenValue();
                    IO.println(message);

                }));
    }


    @Bean
    JdbcUserDetailsManager jdbcUserDetailsManager(DataSource dataSource) {
        var u = new JdbcUserDetailsManager(dataSource);
        u.setEnableUpdatePassword(true);
        return u;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}

/*

*/

// authentication = who
// authorization = what rights