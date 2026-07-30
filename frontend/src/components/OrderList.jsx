import OrderCard from './OrderCard';

export default function OrderList({ pedidos, onAtualizarStatus }) {
  if (pedidos.length === 0) {
    return <p className="empty-state">Nenhum pedido cadastrado ainda. Crie o primeiro ao lado! 🚀</p>;
  }

  return (
    <ul className="order-list">
      {pedidos.map((pedido) => (
        <OrderCard key={pedido.id} pedido={pedido} onAtualizarStatus={onAtualizarStatus} />
      ))}
    </ul>
  );
}
