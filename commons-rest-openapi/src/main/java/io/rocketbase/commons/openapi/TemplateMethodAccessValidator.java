package io.rocketbase.commons.openapi;

import io.pebbletemplates.pebble.attributes.methodaccess.MethodAccessValidator;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;

import java.lang.reflect.Method;
import java.time.temporal.TemporalAccessor;
import java.util.*;

/**
 * Decides which methods the generator templates may call.
 * <p>
 * Pebble 4.2 replaced its permissive default with an allowlist that rejects our own model getters. Its
 * {@code AllowlistMethodAccessValidator} does not exist in older Pebble versions, and an application decides
 * which Pebble version ends up on the classpath. This validator only implements {@link MethodAccessValidator},
 * which is unchanged since Pebble 3, so the generator works whichever version wins.
 * <p>
 * Allowed: methods declared in {@code io.rocketbase.*} and Pebble's own helpers (e.g. {@code loop.last}),
 * methods on common JDK value and collection types, spring-data's paging properties, and
 * {@code toString}/{@code equals}/{@code hashCode}. Everything else, notably {@code getClass()} and
 * anything on {@link Class}, is rejected.
 */
public class TemplateMethodAccessValidator implements MethodAccessValidator {

    // our own model/config classes, and pebble's own template helpers such as the loop variable (loop.last)
    protected static final List<String> ALLOWED_PACKAGES = List.of("io.rocketbase.", "io.pebbletemplates.");

    protected static final Set<String> OBJECT_METHODS = Set.of("toString", "equals", "hashCode");

    protected static final Set<Class<?>> ALLOWED_TYPES = Set.of(
            String.class, Number.class, Boolean.class, Character.class, Enum.class,
            Collection.class, Map.class, Map.Entry.class, Iterator.class, Optional.class,
            TemporalAccessor.class,
            DataWebProperties.class, DataWebProperties.Pageable.class, DataWebProperties.Sort.class);

    @Override
    public boolean isMethodAccessAllowed(Object object, Method method) {
        Class<?> declaringClass = method.getDeclaringClass();
        if (declaringClass == Object.class) {
            return OBJECT_METHODS.contains(method.getName());
        }
        String declaringName = declaringClass.getName();
        if (ALLOWED_PACKAGES.stream().anyMatch(declaringName::startsWith)) {
            return true;
        }
        return ALLOWED_TYPES.stream().anyMatch(type -> type.isInstance(object));
    }
}
