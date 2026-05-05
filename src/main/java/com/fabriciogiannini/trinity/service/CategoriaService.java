package com.fabriciogiannini.trinity.service;

import com.fabriciogiannini.trinity.dto.CategoriaRequestDTO;
import com.fabriciogiannini.trinity.model.Categoria;
import com.fabriciogiannini.trinity.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> listar() {
        return repository.findAll();
    }

    public Categoria criar(CategoriaRequestDTO dto) {
        Categoria categoria = Categoria.builder()
                .nome(dto.nome())
                .build();

        return repository.save(categoria);
    }
}