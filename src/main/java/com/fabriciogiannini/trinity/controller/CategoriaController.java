package com.fabriciogiannini.trinity.controller;

import com.fabriciogiannini.trinity.model.Categoria;
import com.fabriciogiannini.trinity.service.CategoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fabriciogiannini.trinity.dto.CategoriaRequestDTO;
import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    public ResponseEntity<Categoria> criar(@RequestBody CategoriaRequestDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }
}