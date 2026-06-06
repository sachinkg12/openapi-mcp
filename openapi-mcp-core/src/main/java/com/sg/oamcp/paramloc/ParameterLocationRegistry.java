package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Maps each {@link ParameterLocation} to its strategy. Adding a new location (for example cookie or
 * multipart) is a new strategy class plus registering it here. No other class changes.
 */
public final class ParameterLocationRegistry {

    private final Map<ParameterLocation, ParameterLocationStrategy> byLocation =
            new EnumMap<>(ParameterLocation.class);

    public ParameterLocationRegistry(List<ParameterLocationStrategy> strategies) {
        for (ParameterLocationStrategy s : strategies) {
            byLocation.put(s.handles(), s);
        }
    }

    public ParameterLocationStrategy strategyFor(ParameterLocation location) {
        ParameterLocationStrategy s = byLocation.get(location);
        if (s == null) {
            throw new IllegalStateException(
                    "No strategy registered for parameter location " + location);
        }
        return s;
    }

    public static ParameterLocationRegistry defaults() {
        return new ParameterLocationRegistry(
                List.of(
                        new QueryParameterStrategy(),
                        new PathParameterStrategy(),
                        new HeaderParameterStrategy(),
                        new BodyParameterStrategy()));
    }
}
