import { useCallback, useEffect, useState } from 'react';
import OrderForm from '../components/OrderForm';
import OrderList from '../components/OrderList';
import * as pedidoService from '../api/pedidoService';

export default function OrdersPage() {
  const [pedidos, setPedidos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(null);

  const carregarPedidos = useCallback(async () => {
    setErro(null);
    try {
      const dados = await pedidoService.listarPedidos();
      setPedidos(dados);
    } catch (err) {
      setErro('Nao foi possivel carregar os pedidos. Tente novamente.');
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarPedidos();
  }, [carregarPedidos]);

  async function handleCriarPedido(dadosPedido) {
    const novoPedido = await pedidoService.criarPedido(dadosPedido);
    setPedidos((atual) => [novoPedido, ...atual]);
  }

  async function handleAtualizarStatus(id, novoStatus) {
    const pedidoAtualizado = await pedidoService.atualizarStatusPedido(id, novoStatus);
    setPedidos((atual) => atual.map((p) => (p.id === id ? pedidoAtualizado : p)));
  }

  return (
    <div className="orders-page">
      <section className="orders-page__form">
        <OrderForm onCriarPedido={handleCriarPedido} />
      </section>

      <section className="orders-page__lista">
        <div className="orders-page__cabecalho">
          <h2>Pedidos</h2>
          <button className="btn-secundario" onClick={carregarPedidos}>
            Atualizar
          </button>
        </div>

        {carregando && <p>Carregando pedidos...</p>}
        {erro && <p className="form-erro">{erro}</p>}
        {!carregando && !erro && <OrderList pedidos={pedidos} onAtualizarStatus={handleAtualizarStatus} />}
      </section>
    </div>
  );
}
