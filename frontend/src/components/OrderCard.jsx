import { useState } from 'react';
import StatusBadge from './StatusBadge';
import { STATUS_PEDIDO, TRANSICOES_PERMITIDAS } from '../constants/status';

function formatarData(isoString) {
  if (!isoString) return '-';
  return new Date(isoString).toLocaleString('pt-BR');
}

export default function OrderCard({ pedido, onAtualizarStatus }) {
  const [atualizando, setAtualizando] = useState(false);
  const proximosStatus = TRANSICOES_PERMITIDAS[pedido.status] || [];

  async function handleMudarStatus(event) {
    const novoStatus = event.target.value;
    if (!novoStatus) return;

    setAtualizando(true);
    try {
      await onAtualizarStatus(pedido.id, novoStatus);
    } finally {
      setAtualizando(false);
      event.target.value = '';
    }
  }

  return (
    <li className="order-card">
      <div className="order-card__header">
        <div>
          <strong>Pedido #{pedido.id}</strong>
          <span className="order-card__cliente">{pedido.cliente}</span>
        </div>
        <StatusBadge status={pedido.status} />
      </div>

      <p className="order-card__endereco">
        <span aria-hidden="true">📍</span> {pedido.enderecoEntrega}
      </p>

      <ul className="order-card__itens">
        {pedido.itens.map((item) => (
          <li key={item.id}>
            {item.quantidade}x {item.nomeProduto}
          </li>
        ))}
      </ul>

      <div className="order-card__footer">
        <span className="order-card__data">Atualizado em {formatarData(pedido.atualizadoEm)}</span>

        {proximosStatus.length > 0 ? (
          <select onChange={handleMudarStatus} disabled={atualizando} defaultValue="">
            <option value="" disabled>
              {atualizando ? 'Atualizando...' : 'Mudar status para...'}
            </option>
            {proximosStatus.map((status) => (
              <option key={status} value={status}>
                {STATUS_PEDIDO[status].rotulo}
              </option>
            ))}
          </select>
        ) : (
          <span className="order-card__finalizado">Pedido finalizado</span>
        )}
      </div>
    </li>
  );
}
