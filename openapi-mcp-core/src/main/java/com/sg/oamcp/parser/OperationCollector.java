package com.sg.oamcp.parser;

import com.sg.oamcp.model.OperationView;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Walks paths in an {@link OpenAPI} and yields one {@link OperationView} per operation. */
public final class OperationCollector {

    public List<OperationView> collect(OpenAPI api) {
        List<OperationView> out = new ArrayList<>();
        if (api.getPaths() == null) {
            return out;
        }
        for (Map.Entry<String, PathItem> entry : api.getPaths().entrySet()) {
            String path = entry.getKey();
            PathItem item = entry.getValue();
            for (Map.Entry<PathItem.HttpMethod, io.swagger.v3.oas.models.Operation> opEntry :
                    item.readOperationsMap().entrySet()) {
                out.add(new OperationView(path, opEntry.getKey(), opEntry.getValue()));
            }
        }
        return out;
    }
}
