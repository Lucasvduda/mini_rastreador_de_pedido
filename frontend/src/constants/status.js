/**
 * Espelha o enum StatusPedido do back-end. Mantido em um unico lugar para
 * facilitar a exibicao (rotulo em portugues + cor) em qualquer tela.
 */
export const STATUS_PEDIDO = {
  RECEBIDO: { rotulo: 'Recebido', cor: '#2563eb' },
  EM_PREPARO: { rotulo: 'Em preparo', cor: '#d97706' },
  SAIU_PARA_ENTREGA: { rotulo: 'Saiu para entrega', cor: '#7c3aed' },
  ENTREGUE: { rotulo: 'Entregue', cor: '#16a34a' },
  CANCELADO: { rotulo: 'Cancelado', cor: '#dc2626' },
};

/** Proximos status permitidos a partir do status atual (espelha a regra do back-end). */
export const TRANSICOES_PERMITIDAS = {
  RECEBIDO: ['EM_PREPARO', 'CANCELADO'],
  EM_PREPARO: ['SAIU_PARA_ENTREGA', 'CANCELADO'],
  SAIU_PARA_ENTREGA: ['ENTREGUE', 'CANCELADO'],
  ENTREGUE: [],
  CANCELADO: [],
};
