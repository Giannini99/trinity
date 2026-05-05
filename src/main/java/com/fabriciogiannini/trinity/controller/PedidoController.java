package com.fabriciogiannini.trinity.controller;

import com.fabriciogiannini.trinity.dto.PedidoRequestDTO;
import com.fabriciogiannini.trinity.model.Pedido;
import com.fabriciogiannini.trinity.service.PedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Pedido> criarPedido(@RequestBody PedidoRequestDTO dto,
                                              Authentication authentication) {
        Pedido pedido = service.criarPedido(authentication.getName(), dto);
        return ResponseEntity.status(201).body(pedido);
    }

    @GetMapping
    public ResponseEntity<List<Pedido>> listarPedidos(Authentication authentication) {
        return ResponseEntity.ok(service.listarPedidosDoUsuario(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id,
                                              Authentication authentication) {
        Pedido pedido = service.buscarPedidoPorId(authentication.getName(), id);
        return ResponseEntity.ok(pedido);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Pedido> cancelar(@PathVariable Long id,
                                           Authentication authentication) {
        Pedido pedido = service.cancelarPedido(authentication.getName(), id);
        return ResponseEntity.ok(pedido);
    }
}