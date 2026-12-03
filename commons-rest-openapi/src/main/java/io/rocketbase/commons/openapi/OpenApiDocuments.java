package io.rocketbase.commons.openapi;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.core.util.Json31;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import tools.jackson.databind.JsonNode;

import java.io.File;
import java.nio.file.Files;
import java.util.Set;

/**
 * Reads OpenAPI 3.0 and 3.1 documents and resolves schema types across both versions.
 */
@UtilityClass
public class OpenApiDocuments {

    /**
     * Parses an OpenAPI document with the mapper matching its "openapi" version: 3.1 schemas
     * carry their type in a "type" array, which only the 3.1 mapper reads into {@link Schema#getTypes()}.
     */
    @SneakyThrows
    public OpenAPI read(byte[] json) {
        JsonNode version = Json.mapper().readTree(json).get("openapi");
        boolean v31 = version != null && version.asString().startsWith("3.1");
        return (v31 ? Json31.mapper() : Json.mapper()).readValue(json, OpenAPI.class);
    }

    @SneakyThrows
    public OpenAPI read(File file) {
        return read(Files.readAllBytes(file.toPath()));
    }

    /**
     * The schema's type: {@link Schema#getType()} for OpenAPI 3.0, the first non-null entry of
     * {@link Schema#getTypes()} for 3.1 (where a nullable string is {@code ["string", "null"]}).
     */
    public String typeOf(Schema<?> schema) {
        if (schema == null) {
            return null;
        }
        if (schema.getType() != null) {
            return schema.getType();
        }
        Set<String> types = schema.getTypes();
        if (types == null) {
            return null;
        }
        return types.stream().filter(t -> !"null".equals(t)).findFirst().orElse(null);
    }
}
