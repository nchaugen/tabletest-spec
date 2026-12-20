package org.tabletest.spec.runner;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Test function signatures for the run fixtures: one method for each list of parameter kinds.
 * The method name joins the kinds with {@code _}. A {@code value} parameter is a {@code String},
 * which does not take a set; a {@code set} parameter is a {@code Set<String>}, which does.
 * The JVM runner reads only the parameter types, so the methods have no body.
 */
@SuppressWarnings("unused")
final class Shapes {

    private Shapes() {
    }

    static void value(String a) {
    }

    static void value_value(String a, String b) {
    }

    static void value_value_value(String a, String b, String c) {
    }

    static void set(Set<String> a) {
    }

    static void value_set(String a, Set<String> b) {
    }

    static void set_value(Set<String> a, String b) {
    }

    static void set_set(Set<String> a, Set<String> b) {
    }

    /** The method for a list of parameter kinds, or an error that names the method to add. */
    static Method method(List<String> kinds) {
        String name = String.join("_", kinds);
        return Arrays.stream(Shapes.class.getDeclaredMethods())
            .filter(method -> method.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No method for the parameter kinds " + kinds + ": add a method `" + name + "("
                    + kinds.stream().map(Shapes::javaType).collect(Collectors.joining(", "))
                    + ")` to Shapes"
            ));
    }

    private static String javaType(String kind) {
        return switch (kind) {
            case "value" -> "String";
            case "set" -> "Set<String>";
            default -> throw new IllegalArgumentException("Unknown parameter kind: " + kind);
        };
    }
}
