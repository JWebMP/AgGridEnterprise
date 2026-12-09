package com.jwebmp.plugins.aggridenterprise.options.modules;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * AG Grid Enterprise: Advanced Filtering Configuration Module
 *
 * Encapsulates advanced filter builder and set filter options for enterprise filtering UI.
 *
 * @param <J> Generic type for fluent builder pattern (CRTP)
 */
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdvancedFilteringOptions<J extends AdvancedFilteringOptions<J>>
        extends com.jwebmp.plugins.aggrid.options.AdvancedFilterOptions<J> {
    @JsonIgnore
    private transient J parent;

    /**
     * Include hidden columns in the advanced filter builder. By default, hidden columns are excluded.
     */
    @JsonProperty("includeHiddenColumnsInAdvancedFilter")
    private Boolean includeHiddenColumnsInAdvancedFilter;

    /**
     * DOM element or selector to insert the advanced filter builder into.
     * If not specified, uses a default location.
     */
    @JsonProperty("advancedFilterParent")
    private Object advancedFilterParent;

    /**
     * Initial advanced filter parameters. Sets the starting filter state.
     */
    @JsonProperty("advancedFilterParams")
    private Object advancedFilterParams;

    // ===== Constructors & Parent Management =====

    public AdvancedFilteringOptions() {}

    public AdvancedFilteringOptions(J parent) {
        this.parent = parent;
    }

    /**
     * Get the parent AgGridEnterpriseOptions instance for fluent chaining.
     *
     * @return parent options object
     */
    public J parent() {
        return parent;
    }

    public J getParent() {
        return parent;
    }

    public J setParent(J parent) {
        this.parent = parent;
        return (J) this;
    }

    // ===== Property Getters & Fluent Setters =====

    public Boolean getIncludeHiddenColumnsInAdvancedFilter() {
        return includeHiddenColumnsInAdvancedFilter;
    }

    public J setIncludeHiddenColumnsInAdvancedFilter(
            Boolean includeHiddenColumnsInAdvancedFilter) {
        this.includeHiddenColumnsInAdvancedFilter = includeHiddenColumnsInAdvancedFilter;
        return (J) this;
    }

    public Object getAdvancedFilterParent() {
        return advancedFilterParent;
    }

    public J setAdvancedFilterParent(Object advancedFilterParent) {
        this.advancedFilterParent = advancedFilterParent;
        return (J) this;
    }

    public Object getAdvancedFilterParams() {
        return advancedFilterParams;
    }

    public J setAdvancedFilterParams(Object advancedFilterParams) {
        this.advancedFilterParams = advancedFilterParams;
        return (J) this;
    }
}
