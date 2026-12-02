package com.example.inventory.controller;

import com.example.inventory.dto.GinRequest;
import com.example.inventory.dto.GinResponse;
import com.example.inventory.service.GinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gins")
@Tag(name = "Goods Issue Note (GIN)", description = "Stock out - decreases stock")
public class GinController {

    private final GinService ginService;

    public GinController(GinService ginService) {
        this.ginService = ginService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a GIN and decrease stock (409 if stock is insufficient)")
    public GinResponse register(@Valid @RequestBody GinRequest request) {
        return ginService.register(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a GIN by id")
    public GinResponse get(@PathVariable Long id) {
        return ginService.getById(id);
    }

    @GetMapping
    @Operation(summary = "List all GINs")
    public List<GinResponse> list() {
        return ginService.getAll();
    }
}
