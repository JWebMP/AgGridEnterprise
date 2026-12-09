package com.jwebmp.plugins.aggridenterprise;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.plugins.agchartsenterprise.AgChartsEnterprisePageConfigurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AgGridEnterprisePageConfiguratorTest {

    private String previousProperty;

    @BeforeEach
    void clearKeys() {
        previousProperty = System.getProperty("ag.grid.license");
        System.clearProperty("ag.grid.license");
        AgGridEnterprisePageConfigurator.setAG_GRID_LICENSE_KEY("");
    }

    @AfterEach
    void restoreKeys() {
        AgGridEnterprisePageConfigurator.setAG_GRID_LICENSE_KEY("");
        if (previousProperty == null) {
            System.clearProperty("ag.grid.license");
        } else {
            System.setProperty("ag.grid.license", previousProperty);
        }
    }

    private static Map<String, String> deps(Class<?> type) {
        Map<String, String> map = new HashMap<>();
        for (TsDependency d : type.getAnnotationsByType(TsDependency.class)) {
            map.put(d.value(), d.version());
        }
        return map;
    }

    @Test
    void contributesGridAndChartsEnterprisePackagesAtMatchingMajors() {
        Map<String, String> deps = deps(AgGridEnterprisePageConfigurator.class);
        assertEquals(Map.of("ag-grid-enterprise", "^36.3.0", "ag-charts-enterprise", "^14.3.0"), deps);
        assertEquals("36.3.0", AgGridEnterprisePageConfigurator.class
                .getAnnotation(PluginInformation.class).pluginVersion());
    }

    @Test
    void chartsEnterpriseDeclarationAgreesWithTheAgChartsEnterpriseModule() {
        // the same npm package is declared by both modules; the app build keeps the first one it scans, so the
        // two declarations must never drift apart
        assertEquals(
                deps(AgChartsEnterprisePageConfigurator.class).get("ag-charts-enterprise"),
                deps(AgGridEnterprisePageConfigurator.class).get("ag-charts-enterprise"));
    }

    @Test
    void bootImportsRegisterEnterpriseModuleAndLicenceManager() {
        Map<String, String> refs = new HashMap<>();
        for (NgBootImportReference r :
                AgGridEnterprisePageConfigurator.class.getAnnotationsByType(NgBootImportReference.class)) {
            refs.put(r.value(), r.reference());
        }
        assertEquals("ag-grid-enterprise", refs.get("AllEnterpriseModule"));
        assertEquals("ag-grid-enterprise", refs.get("LicenseManager"));
        assertEquals("ag-grid-community", refs.get("ModuleRegistry"));
    }

    private static String headHtml(Page<?> page) {
        return page.getHead().toString(true);
    }

    @Test
    void injectsConfiguredLicenceKeyIntoTheHeadWithEscaping() {
        AgGridEnterprisePageConfigurator.setAG_GRID_LICENSE_KEY("KEY'with\\odd");
        Page<?> page = new Page<>();
        assertSame(page, new AgGridEnterprisePageConfigurator().configureAngular(page));
        String head = headHtml(page);
        assertTrue(head.contains("window.AG_GRID_LICENSE_KEY = 'KEY\\'with\\\\odd';"), head);
    }

    @Test
    void fallsBackToTheSystemPropertyAndOtherwiseInjectsNothing() {
        Page<?> none = new Page<>();
        new AgGridEnterprisePageConfigurator().configureAngular(none);
        assertFalse(headHtml(none).contains("AG_GRID_LICENSE_KEY"), "no key configured: evaluation mode, no script");

        System.setProperty("ag.grid.license", "FROM_PROPERTY");
        Page<?> viaProperty = new Page<>();
        new AgGridEnterprisePageConfigurator().configureAngular(viaProperty);
        assertTrue(headHtml(viaProperty).contains("window.AG_GRID_LICENSE_KEY = 'FROM_PROPERTY';"));

        System.setProperty("ag.grid.license", "   ");
        Page<?> blank = new Page<>();
        new AgGridEnterprisePageConfigurator().configureAngular(blank);
        assertFalse(headHtml(blank).contains("AG_GRID_LICENSE_KEY"), "blank key must be ignored");
    }

    @Test
    void configureAndEnabledAreHarmless() {
        Page<?> page = new Page<>();
        AgGridEnterprisePageConfigurator configurator = new AgGridEnterprisePageConfigurator();
        assertSame(page, configurator.configure(page));
        assertTrue(configurator.enabled());
    }
}
