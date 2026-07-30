package com.minirastreador.pedidos.controller;

import com.minirastreador.pedidos.dto.pedido.AtualizarStatusRequest;
import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;
import com.minirastreador.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints protegidos (exigem JWT valido) para gerenciamento de pedidos.
 */
@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Criacao, consulta e atualizacao de status de pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(summary = "Cria um novo pedido associado ao usuario autenticado")
    @PostMapping
    public ResponseEntity<PedidoResponse> criar(
            @Valid @RequestBody CriarPedidoRequest request,
            Authentication authentication
    ) {
        String emailUsuario = authentication.getName();
        PedidoResponse pedido = pedidoService.criar(request, emailUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @Operation(summary = "Atualiza o status de um pedido existente")
    @PutMapping("/{id}/status")
    public ResponseEntity<PedidoResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request
    ) {
        return ResponseEntity.ok(pedidoService.atualizarStatus(id, request));
    }

    @Operation(summary = "Lista todos os pedidos cadastrados")
    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @Operation(summary = "Busca um pedido pelo seu ID")
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }
}
