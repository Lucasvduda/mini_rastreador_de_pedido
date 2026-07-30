import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { usuario, sair, autenticado } = useAuth();
  const navigate = useNavigate();

  function handleSair() {
    sair();
    navigate('/login');
  }

  return (
    <header className="navbar">
      <div className="navbar__marca">
        🛵 <span>Mini Rastreador de Pedidos</span>
      </div>
      {autenticado && (
        <div className="navbar__usuario">
          <span>Ola, {usuario.nome}</span>
          <button className="btn-secundario" onClick={handleSair}>
            Sair
          </button>
        </div>
      )}
    </header>
  );
}
