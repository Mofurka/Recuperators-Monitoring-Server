package ru.pss.monitoring.adapters.config;

import ru.pss.monitoring.domain.model.version.Version;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class VersionDeserializer extends ValueDeserializer<Version> {

    @Override
    public Version deserialize(tools.jackson.core.JsonParser p, DeserializationContext ctxt) throws JacksonException {
        String versionStr = p.getValueAsString();
        return new Version(versionStr);
    }
}
