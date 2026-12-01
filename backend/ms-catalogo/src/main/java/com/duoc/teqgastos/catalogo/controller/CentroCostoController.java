package com.duoc.teqgastos.catalogo.controller;

import com.duoc.teqgastos.catalogo.dto.CentroCostoRequest;
import com.duoc.teqgastos.catalogo.model.CentroCosto;
import com.duoc.teqgastos.catalogo.service.CentroCostoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/centros-costo")
public class CentroCostoController {

    private final CentroCostoService service;

    public CentroCostoController(CentroCostoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CentroCosto> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<CentroCosto> crear(@Valid @RequestBody CentroCostoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
