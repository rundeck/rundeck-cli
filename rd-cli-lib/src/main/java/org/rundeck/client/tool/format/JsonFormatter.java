package org.rundeck.client.tool.format;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.util.Optional;
import java.util.function.Function;

public class JsonFormatter extends BaseDataOutputFormatter {
    final ObjectMapper mapper;

    public JsonFormatter() {
        super();
        this.mapper = mapper();
    }

    public JsonFormatter(final Function<Object, Optional<Formatable>> dataFormatter) {
        super(dataFormatter);
        this.mapper = mapper();
    }

    public JsonFormatter(final OutputFormatter base) {
        super(base);
        this.mapper = mapper();
    }

    public JsonFormatter(
            final OutputFormatter base,
            final Function<Object, Optional<Formatable>> dataFormatter
    ) {
        super(base, dataFormatter);
        this.mapper = mapper();
    }

    public JsonFormatter(final ObjectMapper mapper, final OutputFormatter base) {
        super(base);
        this.mapper = mapper;
    }

    /**
     * {@link Preformatted} is terminal text. Write it as a string so colored map keys
     * survive {@code RD_FORMAT=json}.
     */
    private static ObjectMapper mapper() {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addSerializer(Preformatted.class, new PreformattedSerializer(false));
        module.addKeySerializer(Preformatted.class, new PreformattedSerializer(true));
        mapper.registerModule(module);
        return mapper;
    }

    private static final class PreformattedSerializer extends JsonSerializer<Preformatted> {
        private final boolean key;

        private PreformattedSerializer(boolean key) {
            this.key = key;
        }

        @Override
        public void serialize(Preformatted value, JsonGenerator gen, SerializerProvider serializers)
                throws IOException
        {
            if (key) {
                gen.writeFieldName(value.toString());
            } else {
                gen.writeString(value.toString());
            }
        }
    }

    public JsonFormatter(
            final OutputFormatter base,
            final Function<Object, Optional<Formatable>> dataFormatter,
            final ObjectMapper mapper
    ) {
        super(base, dataFormatter);
        this.mapper = mapper;
    }

    @Override
    protected String formatObject(final Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected boolean canFormatObject(final Object value) {
        return true;
    }

    @Override
    protected OutputFormatter withBase(
            final Function<Object, Optional<Formatable>> dataFormatter, final OutputFormatter base
    ) {

        return new JsonFormatter(base, dataFormatter, mapper);
    }
}