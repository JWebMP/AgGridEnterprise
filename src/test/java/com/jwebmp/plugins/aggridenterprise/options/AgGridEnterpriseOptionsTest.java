package com.jwebmp.plugins.aggridenterprise.options;

import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Log4j2
class AgGridEnterpriseOptionsTest {

    @Test
    void getSuppressAggFuncInHeader() {
        AgGridEnterpriseOptions<?> agGridEnterpriseOptions = new AgGridEnterpriseOptions<>();

        agGridEnterpriseOptions.configureRowGrouping().setGroupDefaultExpanded(2);

        agGridEnterpriseOptions.configureRowGrouping().setRowGroupPanelShow("onlyWhenGrouping");
        assertEquals(2, agGridEnterpriseOptions.getRowGrouping().getGroupDefaultExpanded());
        assertEquals(
                "onlyWhenGrouping", agGridEnterpriseOptions.getRowGrouping().getRowGroupPanelShow());
        System.out.println("options - " + agGridEnterpriseOptions.toJson());
        assertTrue(agGridEnterpriseOptions.toJson().contains("onlyWhenGrouping"));

        agGridEnterpriseOptions.configurePivoting().setPivotMode(true);
        String json = agGridEnterpriseOptions.toJson();
        System.out.println("options - " + json);
        assertTrue(json.contains("pivotMode"));
        // ensure no duplicate keys for pivotMode
        assertEquals(json.indexOf("\"pivotMode\""), json.lastIndexOf("\"pivotMode\""));
    }

    @Test
    void configureRowGroupingAfterCommercialModuleAssignment() {
        AgGridEnterpriseOptions<?> agGridEnterpriseOptions = new AgGridEnterpriseOptions<>();
        agGridEnterpriseOptions.setRowGrouping(
                new com.jwebmp.plugins.aggrid.options.RowGroupingOptions<>().setRowGroupPanelShow("always"));

        agGridEnterpriseOptions.configureRowGrouping().setSuppressAggFuncInHeader(true);

        String json = agGridEnterpriseOptions.toJson();
        assertTrue(json.contains("rowGroupPanelShow"));
        assertTrue(json.contains("suppressAggFuncInHeader"));
        assertEquals(json.indexOf("\"rowGroupPanelShow\""), json.lastIndexOf("\"rowGroupPanelShow\""));
    }

    @Test
    void concreteEnterpriseGridConvertsCommercialOptionsToEnterpriseModules() {
        com.jwebmp.plugins.aggrid.options.AgGridOptions<?> commercialOptions =
                new com.jwebmp.plugins.aggrid.options.AgGridOptions<>()
                        .setRowGrouping(new com.jwebmp.plugins.aggrid.options.RowGroupingOptions<>()
                                .setRowGroupPanelShow("always"));
        TestEnterpriseGrid grid = new TestEnterpriseGrid();
        grid.setOptions(commercialOptions);

        AgGridEnterpriseOptions<?> enterpriseOptions = grid.getOptions();
        enterpriseOptions.configureRowGrouping().setSuppressAggFuncInHeader(true);

        String json = enterpriseOptions.toJson();
        assertTrue(json.contains("rowGroupPanelShow"));
        assertTrue(json.contains("suppressAggFuncInHeader"));
        assertEquals(json.indexOf("\"rowGroupPanelShow\""), json.lastIndexOf("\"rowGroupPanelShow\""));
    }

    static class TestEnterpriseGrid extends com.jwebmp.plugins.aggridenterprise.AgGridEnterprise<TestEnterpriseGrid> {
        @Override
        public <
                        T extends
                                java.util.Collection<T>
                                        & com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation<T>>
                T fetchData() {
            return null;
        }

        @Override
        public String getRowIdFieldName() {
            return "id";
        }
    }
}
