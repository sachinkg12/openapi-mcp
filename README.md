# openapi-mcp

Turns an OpenAPI 3.x specification into a working MCP (Model Context Protocol) server.

Generated tools are exposed over Streamable HTTP at `/mcp`, ready for any MCP client (Claude Desktop, Postman, custom). A bundled web UI lets you paste or upload a spec and try the generated tools against the real backend without writing any glue code.

## Modules

| module                       | purpose                                                            |
|------------------------------|--------------------------------------------------------------------|
| `openapi-mcp-core`           | Pure conversion library. No Spring, no MCP runtime dependency.    |
| `openapi-mcp-server`         | Spring Boot 3 starter that publishes generated tools over MCP.    |
| `openapi-mcp-gradle-plugin`  | Build-time task that produces a tool catalogue report.            |
| `demo-petstore`              | Demo Spring Boot app that proxies `petstore3.swagger.io`.         |
| `plugin-demo`                | Tiny consumer project that applies the Gradle plugin.             |

## Design pattern map

| Pattern                    | Class                                                     |
|----------------------------|-----------------------------------------------------------|
| Adapter                    | `OperationToToolAdapter`, `SchemaToJsonSchemaAdapter`     |
| Strategy                   | `ToolNamingStrategy`, `ParameterLocationStrategy`         |
| Decorator                  | `AuthDecorator` (`Bearer`, `ApiKeyHeader`, `Composite`)   |
| Chain of Responsibility    | `ErrorMappingChain` over `ErrorMappingHandler`            |
| Specification              | `OperationSpecification`, `CompositeSpec`                 |
| Builder                    | `ToolDefinitionBuilder`                                   |
| Factory                    | `GeneratedToolFactory`, `AuthDecoratorFactory`            |
| Template Method            | `HttpGeneratedToolCallback`                               |

Adding a new authentication scheme means a new `AuthDecorator` plus a case in
`AuthDecoratorFactory`. Adding cookie or multipart parameters means a new
`ParameterLocationStrategy` plus a registration in
`ParameterLocationRegistry`. Existing classes are not edited. Open for
extension, closed for modification.

## Run the demo

```
./gradlew :demo-petstore:bootRun
```

Then drive the MCP Streamable HTTP endpoint at `http://localhost:8090/mcp`.

```
curl -i -X POST http://localhost:8090/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-03-26","capabilities":{},"clientInfo":{"name":"curl","version":"0.1"}}}'

# pick up Mcp-Session-Id from the response, then:
curl -X POST http://localhost:8090/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -H "Mcp-Session-Id: $SID" \
  -d '{"jsonrpc":"2.0","method":"notifications/initialized"}'

curl -X POST http://localhost:8090/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -H "Mcp-Session-Id: $SID" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"petstore_getPetById","arguments":{"petId":10}}}'
```

## Run the build-time plugin

```
cd plugin-demo
../gradlew generateMcpReport
cat build/openapi-mcp/tools.txt
```

## Build everything

```
./gradlew build spotlessApply
```
