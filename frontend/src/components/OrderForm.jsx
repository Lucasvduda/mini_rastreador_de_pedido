import { useState } from 'react';

const ITEM_VAZIO = { nomeProduto: '', quantidade: 1 };

/**
 * Formulario de criacao de pedido. Mantem seu proprio estado local
 * (nao controlado pelo componente pai) e so notifica a tela superior
 * quando o envio eh concluido com sucesso.
 */
export default function OrderForm({ onCriarPedido }) {
  const [cliente, setCliente] = useState('');
  const [enderecoEntrega, setEnderecoEntrega] = useState('');
  const [itens, setItens] = useState([{ ...ITEM_VAZIO }]);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState(null);

  function atualizarItem(indice, campo, valor) {
    setItens((atual) => atual.map((item, i) => (i === indice ? { ...item, [campo]: valor } : item)));
  }

  function adicionarItem() {
    setItens((atual) => [...atual, { ...ITEM_VAZIO }]);
  }

  function removerItem(indice) {
    setItens((atual) => atual.filter((_, i) => i !== indice));
  }

  function limparFormulario() {
    setCliente('');
    setEnderecoEntrega('');
    setItens([{ ...ITEM_VAZIO }]);
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErro(null);

    const itensValidos = itens
      .filter((item) => item.nomeProduto.trim() !== '')
      .map((item) => ({ nomeProduto: item.nomeProduto.trim(), quantidade: Number(item.quantidade) || 1 }));

    if (itensValidos.length === 0) {
      setErro('Adicione ao menos um item valido ao pedido.');
      return;
    }

    setEnviando(true);
    try {
      await onCriarPedido({ cliente, enderecoEntrega, itens: itensValidos });
      limparFormulario();
    } catch (err) {
      setErro(err.response?.data?.mensagem || 'Nao foi possivel criar o pedido.');
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form className="order-form" onSubmit={handleSubmit}>
      <h2>Novo pedido</h2>

      <label>
        Cliente
        <input
          type="text"
          value={cliente}
          onChange={(e) => setCliente(e.target.value)}
          placeholder="Nome do cliente"
          required
        />
      </label>

      <label>
        Endereco de entrega
        <input
          type="text"
          value={enderecoEntrega}
          onChange={(e) => setEnderecoEntrega(e.target.value)}
          placeholder="Rua, numero, bairro"
          required
        />
      </label>

      <fieldset>
        <legend>Itens do pedido</legend>
        {itens.map((item, indice) => (
          <div className="order-form__item" key={indice}>
            <input
              type="text"
              placeholder="Produto (ex: Pizza calabresa)"
              value={item.nomeProduto}
              onChange={(e) => atualizarItem(indice, 'nomeProduto', e.target.value)}
            />
            <input
              type="number"
              min="1"
              value={item.quantidade}
              onChange={(e) => atualizarItem(indice, 'quantidade', e.target.value)}
            />
            {itens.length > 1 && (
              <button type="button" className="btn-icon" onClick={() => removerItem(indice)} aria-label="Remover item">
                ✕
              </button>
            )}
          </div>
        ))}
        <button type="button" className="btn-secundario" onClick={adicionarItem}>
          + Adicionar item
        </button>
      </fieldset>

      {erro && <p className="form-erro">{erro}</p>}

      <button type="submit" className="btn-primario" disabled={enviando}>
        {enviando ? 'Criando...' : 'Criar pedido'}
      </button>
    </form>
  );
}
