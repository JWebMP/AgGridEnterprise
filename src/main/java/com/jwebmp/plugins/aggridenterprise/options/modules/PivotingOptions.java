package com.jwebmp.plugins.aggridenterprise.options.modules;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * AG Grid Enterprise: Pivot Mode Configuration Module
 *
 * Encapsulates all pivot mode and pivoting configuration options including
 * auto-column generation, total rows, and pivot result processing.
 *
 * @param <J> Generic type for fluent builder pattern (CRTP)
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PivotingOptions<J extends PivotingOptions<J>>
        extends com.jwebmp.plugins.aggrid.options.RowPivotingOptions<J>
{
    @JsonIgnore
    private transient J parent;

    /**
     * Callback triggered when max generated columns exceeded. Can handle error or auto-remove columns.
     */
    @JsonProperty("onPivotMaxColumnsExceeded")
    private Object onPivotMaxColumnsExceeded;

    /**
     * Make pivot functions read-only. Users cannot change aggregation functions in pivot mode.
     */
    @JsonProperty("functionsReadOnly")
    private Boolean functionsReadOnly;

    // ===== Constructors & Parent Management =====

    public PivotingOptions()
    {
    }

    public PivotingOptions(J parent)
    {
        this.parent = parent;
    }

    /**
     * Get the parent AgGridEnterpriseOptions instance for fluent chaining.
     *
     * @return parent options object
     */
    public J parent()
    {
        return parent;
    }

    public J getParent()
    {
        return parent;
    }

    public PivotingOptions<J> setParent(J parent)
    {
        this.parent = parent;
        return this;
    }

    // ===== Property Getters & Fluent Setters =====

    public Object getOnPivotMaxColumnsExceeded()
    {
        return onPivotMaxColumnsExceeded;
    }

    public PivotingOptions<J> setOnPivotMaxColumnsExceeded(Object onPivotMaxColumnsExceeded)
    {
        this.onPivotMaxColumnsExceeded = onPivotMaxColumnsExceeded;
        return this;
    }

    public Boolean getFunctionsReadOnly()
    {
        return functionsReadOnly;
    }

    public PivotingOptions<J> setFunctionsReadOnly(Boolean functionsReadOnly)
    {
        this.functionsReadOnly = functionsReadOnly;
        return this;
    }

}
