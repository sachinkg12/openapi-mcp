package com.sg.oamcp.demo.api;

import com.sg.oamcp.demo.api.dto.GenerateRequest;
import com.sg.oamcp.demo.api.dto.GenerateResultDto;
import com.sg.oamcp.demo.api.dto.InvokeResultDto;
import com.sg.oamcp.demo.api.dto.ToolDto;
import com.sg.oamcp.demo.api.generation.GenerationResult;
import com.sg.oamcp.demo.api.generation.ToolGenerationService;
import com.sg.oamcp.demo.api.invoker.ToolInvoker;
import com.sg.oamcp.demo.api.registry.LiveToolRegistry;
import com.sg.oamcp.demo.api.spec.SpecSource;
import com.sg.oamcp.model.GeneratedTool;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DemoApiController {

    private static final Logger log = LoggerFactory.getLogger(DemoApiController.class);

    private final SpecSource specSource;
    private final LiveToolRegistry registry;
    private final ToolInvoker invoker;
    private final ToolGenerationService generationService;

    public DemoApiController(
            SpecSource specSource,
            LiveToolRegistry registry,
            ToolInvoker invoker,
            ToolGenerationService generationService) {
        this.specSource = specSource;
        this.registry = registry;
        this.invoker = invoker;
        this.generationService = generationService;
    }

    @GetMapping("/spec")
    public ResponseEntity<String> spec() {
        SpecSource.SpecPayload payload = specSource.load();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(payload.contentType()))
                .body(payload.body());
    }

    @GetMapping("/tools")
    public List<ToolDto> tools() {
        return toDtos(registry.tools());
    }

    @PostMapping("/tools/{name}/invoke")
    public InvokeResultDto invoke(
            @PathVariable("name") String name,
            @RequestBody(required = false) Map<String, Object> args) {
        return invoker.invoke(name, args == null ? Map.of() : args);
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody(required = false) GenerateRequest req) {
        GenerationResult result;
        try {
            result =
                    generationService.generate(
                            new ToolGenerationService.Request(
                                    req == null ? null : req.spec(),
                                    req == null ? null : req.specName(),
                                    req == null ? null : req.prefix(),
                                    req == null ? null : req.baseUrl()));
        } catch (IllegalArgumentException e) {
            log.warn("Generation failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    Map.of("code", "INVALID_SPEC", "message", e.getMessage())));
        }

        registry.replace(result);

        return ResponseEntity.ok(
                new GenerateResultDto(
                        toDtos(result.tools()),
                        result.tools().size(),
                        result.tools().size(),
                        result.durationMs(),
                        result.specName(),
                        result.prefix(),
                        result.baseUrl()));
    }

    private static List<ToolDto> toDtos(List<GeneratedTool> tools) {
        List<ToolDto> out = new ArrayList<>(tools.size());
        for (GeneratedTool t : tools) {
            out.add(
                    new ToolDto(
                            t.name(),
                            t.description(),
                            t.httpPlan().httpMethod(),
                            t.httpPlan().pathTemplate(),
                            t.inputSchema()));
        }
        return out;
    }
}
