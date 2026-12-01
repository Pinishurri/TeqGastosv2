package com.duoc.teqgastos.gastos.controller;

import com.duoc.teqgastos.gastos.dto.RendicionRequest;
import com.duoc.teqgastos.gastos.model.Rendicion;
import com.duoc.teqgastos.gastos.service.RendicionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rendiciones")
public class RendicionController {

    private final RendicionService service;

    public RendicionController(RendicionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Rendicion> listar(@RequestParam(required = false) String tecnico) {
        return service.listar(tecnico);
    }

    @PostMapping
    public ResponseEntity<Rendicion> crear(@Valid @RequestBody RendicionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
