package ru.pss.monitoring.adapters.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pss.monitoring.domain.model.version.Version;
import tools.jackson.databind.module.SimpleModule;

@Configuration
public class JacksonConfig {

    @Bean
    public SimpleModule versionModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(Version.class, new VersionSerializer());
        module.addDeserializer(Version.class, new VersionDeserializer());
        return module;
    }
}
