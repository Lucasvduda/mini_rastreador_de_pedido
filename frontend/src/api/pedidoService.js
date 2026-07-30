import httpClient from './httpClient';

/** Lista todos os pedidos cadastrados. */
export function listarPedidos() {
  return httpClient.get('/pedidos').then((res) => res.data);
}

/** Busca um pedido especifico pelo ID. */
export function buscarPedidoPorId(id) {
  return httpClient.get(`/pedidos/${id}`).then((res) => res.data);
}

/**
 * Cria um novo pedido.
 * @param {{cliente: string, enderecoEntrega: string, itens: {nomeProduto: string, quantidade: number}[]}} dados
 */
export function criarPedido(dados) {
  return httpClient.post('/pedidos', dados).then((res) => res.data);
}

/** Atualiza o status de um pedido existente. */
export function atualizarStatusPedido(id, status) {
  return httpClient.put(`/pedidos/${id}/status`, { status }).then((res) => res.data);
}
