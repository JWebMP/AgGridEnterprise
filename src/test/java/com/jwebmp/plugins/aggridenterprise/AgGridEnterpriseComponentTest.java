package com.jwebmp.plugins.aggridenterprise;

import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;
import com.jwebmp.plugins.aggrid.options.AgGridColumnDef;
import com.jwebmp.plugins.aggridenterprise.options.AgGridEnterpriseColumnDef;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AgGridEnterpriseComponentTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static class SalesGrid extends AgGridEnterprise<SalesGrid> {
        @Override
        public <T extends Collection<T> & IJsonRepresentation<T>> T fetchData() {
            return null;
        }

        @Override
        public String getRowIdFieldName() {
            return "id";
        }
    }

    private static String methods(SalesGrid grid) {
        return String.join("\n", grid.methods());
    }

    @Test
    void enterpriseFeatureTogglesAreBoundAndSerialised() {
        SalesGrid grid = new SalesGrid().enableCharts().enableRangeSelection().enablePivotMode();
        String html = grid.toString(true);
        assertTrue(html.contains("[enableCharts]=\"true\""), html);
        assertTrue(html.contains("[enableRangeSelection]=\"true\""), html);
        assertTrue(html.contains("[pivotMode]=\"true\""), html);

        JsonNode options = MAPPER.readTree(grid.getOptions().toJson());
        assertTrue(options.path("enableCharts").asBoolean(), options.toString());
        assertTrue(options.path("pivotMode").asBoolean(), options.toString());
    }

    @Test
    void queuedChartsAreCreatedAfterViewInitAndBlankInputIsIgnored() {
        SalesGrid grid = new SalesGrid()
                .createCrossFilterChart("pie", new String[] {"rep", "sale"}, null)
                .createRangeChart("line", new String[] {"date", "temp"})
                .createCrossFilterChart("   ")
                .createRangeChart((String) null);
        String ts = methods(grid);
        assertTrue(ts.contains("api.createCrossFilterChart({ chartType: 'pie', cellRange: { columns: ['rep','sale'] }, aggFunc: 'sum' });"), ts);
        assertTrue(ts.contains("api.createRangeChart({ chartType: 'line', cellRange: { columns: ['date','temp'] } });"), ts);
        assertEquals(1, ts.split("api\\.createCrossFilterChart\\(", -1).length - 1);

        String empty = methods(new SalesGrid());
        assertTrue(empty.contains("// none queued"), empty);
        assertFalse(empty.contains("api.createCrossFilterChart("), empty);
    }

    @Test
    void chartTypeIsEscapedWhenBuildingTheLiteral() {
        SalesGrid grid = new SalesGrid().createRangeChart("it's", new String[] {"a"});
        assertTrue(methods(grid).contains("chartType: 'it\\'s'"), methods(grid));
    }

    @Test
    void convenienceCrossFilterBuildersEmitTypedParams() {
        SalesGrid grid = new SalesGrid().pieCrossFilter("rep", "sale", null, null);
        String ts = methods(grid);
        int start = ts.indexOf("api.createCrossFilterChart(") + "api.createCrossFilterChart(".length();
        String literal = ts.substring(start, ts.indexOf(");", start));
        JsonNode params = MAPPER.readTree(literal.replaceAll("\s+", " "));
        assertEquals("pie", params.path("chartType").stringValue(null));
        assertEquals("rep", params.path("cellRange").path("columns").get(0).stringValue(null));
        assertEquals("sale", params.path("cellRange").path("columns").get(1).stringValue(null));
        assertEquals("sum", params.path("aggFunc").stringValue(null), "aggFunc defaults to sum");
    }

    @Test
    void containerExpressionIsEmittedAsRawTypeScriptNotAsAString() {
        String ts = methods(new SalesGrid().barCrossFilter("rep", "sale", "avg", "this.container"));
        assertTrue(ts.contains("this.container"), ts);
        assertFalse(ts.contains("\"this.container\""), "container must not be quoted: " + ts);
        assertTrue(ts.contains("\"avg\""), ts);
    }

    @Test
    void rowGroupPivotAndValueHelpersUpgradeCommunityColumnsToEnterpriseColumns() {
        SalesGrid grid = new SalesGrid();
        grid.addColumnDef(new AgGridColumnDef<>("country"));
        grid.addColumnDef(new AgGridColumnDef<>("sport"));
        grid.addColumnDef(new AgGridColumnDef<>("gold"));
        grid.addRowGroup("country").addPivot("sport").addValueColumn("gold", "sum");
        grid.addRowGroup(null).addPivot("missing").addValueColumn(null, "sum"); // tolerated

        List<AgGridColumnDef<?>> defs = grid.getOptions().getColumnDefs();
        assertTrue(defs.get(0) instanceof AgGridEnterpriseColumnDef);
        JsonNode country = MAPPER.readTree(defs.get(0).toJson());
        assertTrue(country.path("rowGroup").asBoolean());
        assertTrue(country.path("enableRowGroup").asBoolean());
        JsonNode sport = MAPPER.readTree(defs.get(1).toJson());
        assertTrue(sport.path("pivot").asBoolean());
        JsonNode gold = MAPPER.readTree(defs.get(2).toJson());
        assertTrue(gold.path("enableValue").asBoolean());
        assertEquals("sum", gold.path("aggFunc").stringValue(null));

        grid.clearPivot();
        JsonNode cleared = MAPPER.readTree(grid.getOptions().getColumnDefs().get(1).toJson());
        assertFalse(cleared.has("pivot"), cleared.toString());
        assertFalse(MAPPER.readTree(grid.getOptions().getColumnDefs().get(0).toJson()).has("enableRowGroup"));
    }

    @Test
    void licenceKeyAttributeIsQuotedAndNullSafe() {
        String html = new SalesGrid().setEnterpriseLicenseKey("a'b\\c").toString(true);
        assertTrue(html.contains("[licenseKey]=\"'a\\'b\\\\c'\""), html);

        String none = new SalesGrid().setEnterpriseLicenseKey(null).setEnterpriseLicenseKey("  ").toString(true);
        assertFalse(none.contains("[licenseKey]"), none);
    }

    @Test
    void suppressFlagsAreBoundOnlyWhenProvided() {
        String unset = new SalesGrid().allowUnbalancedGroups(null).toString(true);
        assertFalse(unset.contains("groupAllowUnbalanced"), unset);
        String set = new SalesGrid().allowUnbalancedGroups(true).toString(true);
        assertTrue(set.contains("[groupAllowUnbalanced]=\"true\""), set);
    }
}
