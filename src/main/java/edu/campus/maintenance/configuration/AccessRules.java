package edu.campus.maintenance.configuration;

import edu.campus.maintenance.accounts.UserStore;
import java.util.Locale;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class AccessRules {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService userDetailsService(UserStore users) {
        return email -> users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
            .map(u -> User.withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRole().name()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        AntPathRequestMatcher apiMatcher = new AntPathRequestMatcher("/api/**");
        HttpStatusEntryPoint apiEntry = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        LoginUrlAuthenticationEntryPoint loginEntry = new LoginUrlAuthenticationEntryPoint("/login");

        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/register", "/css/**", "/webjars/**", "/error").permitAll()
            .requestMatchers("/student/**").hasRole("STUDENT")
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/api/**").hasAnyRole("STUDENT", "ADMIN")
            .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) -> {
                if (apiMatcher.matches(request)) {
                    apiEntry.commence(request, response, exception);
                } else {
                    loginEntry.commence(request, response, exception);
                }
            }));
        return http.build();
    }
}
