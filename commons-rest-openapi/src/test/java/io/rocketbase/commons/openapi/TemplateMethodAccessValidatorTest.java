package io.rocketbase.commons.openapi;

import io.rocketbase.commons.config.OpenApiGeneratorProperties;
import io.rocketbase.commons.openapi.model.ReactQueryVersion;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemplateMethodAccessValidatorTest {

    private final TemplateMethodAccessValidator validator = new TemplateMethodAccessValidator();

    @Test
    void allowsOwnClasses() throws Exception {
        OpenApiGeneratorProperties properties = new OpenApiGeneratorProperties();
        assertTrue(validator.isMethodAccessAllowed(properties, OpenApiGeneratorProperties.class.getMethod("getModelImports")));
        assertTrue(validator.isMethodAccessAllowed(ReactQueryVersion.v5, ReactQueryVersion.class.getMethod("getPackageName")));
    }

    @Test
    void allowsSpringDataPagingProperties() throws Exception {
        DataWebProperties properties = new DataWebProperties();
        assertTrue(validator.isMethodAccessAllowed(properties, DataWebProperties.class.getMethod("getPageable")));
        assertTrue(validator.isMethodAccessAllowed(properties.getPageable(), DataWebProperties.Pageable.class.getMethod("getPageParameter")));
    }

    @Test
    void allowsJdkValueAndCollectionTypes() throws Exception {
        assertTrue(validator.isMethodAccessAllowed("abc", String.class.getMethod("toUpperCase")));
        assertTrue(validator.isMethodAccessAllowed(List.of(1), List.class.getMethod("size")));
        assertTrue(validator.isMethodAccessAllowed(Map.of(), Map.class.getMethod("isEmpty")));
        assertTrue(validator.isMethodAccessAllowed(Instant.now(), Instant.class.getMethod("getEpochSecond")));
        assertTrue(validator.isMethodAccessAllowed("abc", Object.class.getMethod("toString")));
    }

    @Test
    void rejectsReflectionAndForeignTypes() throws Exception {
        assertFalse(validator.isMethodAccessAllowed("abc", Object.class.getMethod("getClass")));
        assertFalse(validator.isMethodAccessAllowed(String.class, Class.class.getMethod("getClassLoader")));
        assertFalse(validator.isMethodAccessAllowed(Runtime.getRuntime(), Runtime.class.getMethod("availableProcessors")));
        assertFalse(validator.isMethodAccessAllowed(Thread.currentThread(), Thread.class.getMethod("getName")));
    }
}
