package com.jwebmp.plugins.aggridenterprise.options.modules;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * AG Grid Enterprise: Server-Side Row Model Configuration Module
 *
 * Encapsulates all Server-Side Row Model (SSRM) configuration options including
 * virtual scrolling, infinite scrolling, caching, and real-time data sync callbacks.
 *
 * @param <J> Generic type for fluent builder pattern (CRTP)
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerSideRowModelOptions<J extends ServerSideRowModelOptions<J>>
        extends com.jwebmp.plugins.aggrid.options.ServerSideRowModelOptions<J>
{
    @JsonIgnore
    private transient J parent;

    /**
     * Suppress infinite scrolling in SSRM. When true, virtual scrolling is disabled
     * and all rows are loaded. v34.2.0 change: infinite scroll now default (enabled).
     */
    @JsonProperty("suppressServerSideInfiniteScroll")
    private Boolean suppressServerSideInfiniteScroll;

    // ===== Constructors & Parent Management =====

    public ServerSideRowModelOptions()
    {
    }

    public ServerSideRowModelOptions(J parent)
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

    public ServerSideRowModelOptions<J> setParent(J parent)
    {
        this.parent = parent;
        return this;
    }

    // ===== Property Getters & Fluent Setters =====

    public Boolean getSuppressServerSideInfiniteScroll()
    {
        return suppressServerSideInfiniteScroll;
    }

    public ServerSideRowModelOptions<J> setSuppressServerSideInfiniteScroll(Boolean suppressServerSideInfiniteScroll)
    {
        this.suppressServerSideInfiniteScroll = suppressServerSideInfiniteScroll;
        return this;
    }
}
