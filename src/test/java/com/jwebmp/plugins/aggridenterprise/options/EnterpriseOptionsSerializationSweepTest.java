package com.jwebmp.plugins.aggridenterprise.options;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.aggridenterprise.AgGridEnterprisePageConfigurator;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class EnterpriseOptionsSerializationSweepTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static List<String> sweep(String packagePath, int[] checked) throws Exception {
        Path classes = Path.of(AgGridEnterprisePageConfigurator.class.getProtectionDomain().getCodeSource()
                .getLocation().toURI());
        List<String> failures = new ArrayList<>();
        try (Stream<Path> files = Files.walk(classes.resolve(packagePath))) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".class"))::iterator) {
                String rel = classes.relativize(file).toString().replace(java.io.File.separatorChar, '.');
                String name = rel.substring(0, rel.length() - ".class".length());
                Class<?> type = Class.forName(name);
                if (type.isEnum() || type.isInterface() || type.isMemberClass()
                        || Modifier.isAbstract(type.getModifiers()) || !Modifier.isPublic(type.getModifiers())) {
                    continue;
                }
                try {
                    Object instance = type.getConstructor().newInstance();
                    String json = instance instanceof JavaScriptPart<?> part
                            ? part.toJson()
                            : MAPPER.writeValueAsString(instance);
                    JsonNode node = MAPPER.readTree(json);
                    assertTrue(node.isObject() || node.isArray(), name + " -> " + json);
                    checked[0]++;
                } catch (NoSuchMethodException skip) {
                    // needs constructor arguments or is a utility class
                } catch (Exception e) {
                    Throwable root = e;
                    while (root.getCause() != null) {
                        root = root.getCause();
                    }
                    failures.add(name + ": " + root.getMessage());
                }
            }
        }
        return failures;
    }

    @Test
    void everyConcreteOptionsAndChartClassSerialisesWhenDefaultConstructed() throws Exception {
        int[] checked = new int[1];
        List<String> failures = new ArrayList<>(sweep("com/jwebmp/plugins/aggridenterprise/options", checked));
        failures.addAll(sweep("com/jwebmp/plugins/aggridenterprise/charts", checked));
        assertTrue(checked[0] > 25, "expected to sweep the enterprise model, only checked " + checked[0]);
        assertTrue(failures.isEmpty(), "classes that cannot be serialised:\n" + String.join("\n", failures));
    }

    @Test
    void emptyEnterpriseOptionsSerialiseToAnEmptyObject() {
        JsonNode json = MAPPER.readTree(new AgGridEnterpriseOptions<>().toJson());
        assertTrue(json.isObject());
        assertEquals(0, json.size(), json.toString());
    }

    @Test
    void enterpriseColumnDefsSerialiseGroupingPivotAndValueFlags() {
        JsonNode json = MAPPER.readTree(new AgGridEnterpriseColumnDef<>("sale")
                .setEnableValue(true)
                .setEnableRowGroup(true)
                .setEnablePivot(true)
                .setAggFunc("avg")
                .toJson());
        assertEquals("sale", json.path("field").stringValue(null));
        assertTrue(json.path("enableValue").asBoolean());
        assertTrue(json.path("enableRowGroup").asBoolean());
        assertTrue(json.path("enablePivot").asBoolean());
        assertEquals("avg", json.path("aggFunc").stringValue(null));
        assertEquals(0, MAPPER.readTree(new AgGridEnterpriseColumnDef<>().toJson()).size());
    }
}
