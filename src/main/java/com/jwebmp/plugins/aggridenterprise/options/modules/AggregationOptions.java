package com.jwebmp.plugins.aggridenterprise.options.modules;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * AG Grid Enterprise: Aggregation Functions Configuration Module
 *
 * Encapsulates aggregation function configuration including custom functions,
 * filtering behavior, and aggregation callbacks.
 *
 * @param <J> Generic type for fluent builder pattern (CRTP)
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AggregationOptions<J extends AggregationOptions<J>>
{
    @JsonIgnore
    private transient J parent;

    /**
     * Don't set filter on initialization. Lets user explicitly configure filters.
     */
    @JsonProperty("suppressSetFilterByDefault")
    private Boolean suppressSetFilterByDefault;

    // ===== Constructors & Parent Management =====

    public AggregationOptions()
    {
    }

    public AggregationOptions(J parent)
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

    public AggregationOptions<J> setParent(J parent)
    {
        this.parent = parent;
        return this;
    }

    // ===== Property Getters & Fluent Setters =====

    public Boolean getSuppressSetFilterByDefault()
    {
        return suppressSetFilterByDefault;
    }

    public AggregationOptions<J> setSuppressSetFilterByDefault(Boolean suppressSetFilterByDefault)
    {
        this.suppressSetFilterByDefault = suppressSetFilterByDefault;
        return this;
    }
}
