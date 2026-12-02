package com.example.inventory.controller;

import com.example.inventory.dto.GrnRequest;
import com.example.inventory.dto.GrnResponse;
import com.example.inventory.service.GrnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grns")
@Tag(name = "Goods Received Note (GRN)", description = "Buy / receive products - increases stock")
public class GrnController {

    private final GrnService grnService;

    public GrnController(GrnService grnService) {
        this.grnService = grnService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a GRN and increase stock")
    public GrnResponse register(@Valid @RequestBody GrnRequest request) {
        return grnService.register(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a GRN by id")
    public GrnResponse get(@PathVariable Long id) {
        return grnService.getById(id);
    }

    @GetMapping
    @Operation(summary = "List all GRNs")
    public List<GrnResponse> list() {
        return grnService.getAll();
    }
}
