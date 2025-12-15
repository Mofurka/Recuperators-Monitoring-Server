package ru.pss.monitoring.adapters.config;

import ru.pss.monitoring.domain.model.version.Version;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

// В infrastructure слое
public class VersionSerializer extends ValueSerializer<Version> {

    @Override
    public void serialize(Version value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
        gen.writeString(value.toString());
    }
}

