package in.all.Config;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
 
import java.util.Arrays;
 
@Configuration
public class CorsConfig {
 
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
 
        // 1. Must be true for Cookies/Authorization headers
        config.setAllowCredentials(true);
 
        // 2. Use AllowedOriginPatterns for better compatibility with credentials
        config.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:3000",
                "http://127.0.0.1:3000"
        ));
 
        // 3. Allowed Methods
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
 
        // 4. Allowed Headers (Wildcard is safer for debugging)
        config.setAllowedHeaders(Arrays.asList("*"));
 
        // 5. Exposed Headers
        config.setExposedHeaders(Arrays.asList("Authorization"));
 
        config.setMaxAge(3600L);
 
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
 
        return new CorsWebFilter(source);
    }
}
 