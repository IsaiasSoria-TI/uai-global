package pe.edu.uai.global.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /** Las fechas de cierre se evalúan con la hora de Perú, no con la del servidor. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("America/Lima"));
    }
}
