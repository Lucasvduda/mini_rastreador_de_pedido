package com.minirastreador.pedidos.repository;

import com.minirastreador.pedidos.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Lista todos os pedidos ordenados do mais recente para o mais antigo,
     * o que reflete melhor a necessidade do front-end de mostrar primeiro
     * os pedidos que estao "em andamento".
     */
    List<Pedido> findAllByOrderByCriadoEmDesc();
}
