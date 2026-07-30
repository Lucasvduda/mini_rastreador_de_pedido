import { STATUS_PEDIDO } from '../constants/status';

export default function StatusBadge({ status }) {
  const info = STATUS_PEDIDO[status] || { rotulo: status, cor: '#6b7280' };

  return (
    <span
      className="status-badge"
      style={{ backgroundColor: `${info.cor}1a`, color: info.cor, borderColor: info.cor }}
    >
      {info.rotulo}
    </span>
  );
}
