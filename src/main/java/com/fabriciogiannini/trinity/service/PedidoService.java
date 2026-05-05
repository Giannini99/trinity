package com.fabriciogiannini.trinity.service;

import com.fabriciogiannini.trinity.dto.PedidoItemRequestDTO;
import com.fabriciogiannini.trinity.dto.PedidoRequestDTO;
import com.fabriciogiannini.trinity.model.*;
import com.fabriciogiannini.trinity.repository.EnderecoRepository;
import com.fabriciogiannini.trinity.repository.PedidoRepository;
import com.fabriciogiannini.trinity.repository.ProdutoRepository;
import com.fabriciogiannini.trinity.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.fabriciogiannini.trinity.exception.NotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final UserRepository userRepository;
    private final EnderecoRepository enderecoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProdutoRepository produtoRepository,
                         UserRepository userRepository,
                         EnderecoRepository enderecoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.userRepository = userRepository;
        this.enderecoRepository = enderecoRepository;
    }

    public Pedido criarPedido(String username, PedidoRequestDTO dto) {
        User usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        Endereco endereco = enderecoRepository.findById(dto.enderecoId())
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado"));

        Pedido pedido = Pedido.builder()
                .dataPedido(LocalDateTime.now())
                .status(StatusPedido.CRIADO)
                .usuario(usuario)
                .endereco(endereco)
                .total(BigDecimal.ZERO)
                .build();

        List<PedidoItem> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (PedidoItemRequestDTO itemDTO : dto.itens()) {
            Produto produto = produtoRepository.findById(itemDTO.produtoId())
                    .orElseThrow(() -> new NotFoundException("Produto não encontrado"));

            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDTO.quantidade()));

            PedidoItem item = PedidoItem.builder()
                    .pedido(pedido)
                    .produto(produto)
                    .quantidade(itemDTO.quantidade())
                    .precoUnitario(precoUnitario)
                    .subtotal(subtotal)
                    .build();

            itens.add(item);
            total = total.add(subtotal);
        }

        pedido.setItens(itens);
        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listarPedidosDoUsuario(String username) {
        User usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        return pedidoRepository.findByUsuario(usuario);
    }

    public Pedido buscarPedidoPorId(String username, Long pedidoId) {
        User usuario = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        if (!pedido.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("Você não tem permissão para acessar este pedido");
        }

        return pedido;
    }

    public Pedido cancelarPedido(String username, Long pedidoId) {
        Pedido pedido = buscarPedidoPorId(username, pedidoId);

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RuntimeException("Pedido já está cancelado");
        }

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RuntimeException("Pedido entregue não pode ser cancelado");
        }

        pedido.setStatus(StatusPedido.CANCELADO);

        return pedidoRepository.save(pedido);
    }
}