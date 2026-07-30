import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import * as authService from '../api/authService';

const AuthContext = createContext(null);

/**
 * Centraliza o estado de autenticacao (usuario logado + token) e expoe
 * as acoes de login/cadastro/logout para o restante da aplicacao,
 * evitando que cada tela precise ler/escrever diretamente no localStorage.
 */
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    const salvo = localStorage.getItem('usuario');
    return salvo ? JSON.parse(salvo) : null;
  });
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState(null);

  useEffect(() => {
    if (usuario) {
      localStorage.setItem('usuario', JSON.stringify(usuario));
    } else {
      localStorage.removeItem('usuario');
    }
  }, [usuario]);

  function salvarSessao(resposta) {
    localStorage.setItem('token', resposta.token);
    const dadosUsuario = { id: resposta.id, nome: resposta.nome, email: resposta.email };
    setUsuario(dadosUsuario);
    return dadosUsuario;
  }

  async function entrar(email, senha) {
    setCarregando(true);
    setErro(null);
    try {
      const resposta = await authService.login({ email, senha });
      return salvarSessao(resposta);
    } catch (err) {
      const mensagem = err.response?.data?.mensagem || 'Nao foi possivel entrar. Verifique suas credenciais.';
      setErro(mensagem);
      throw err;
    } finally {
      setCarregando(false);
    }
  }

  async function cadastrar(nome, email, senha) {
    setCarregando(true);
    setErro(null);
    try {
      const resposta = await authService.registrar({ nome, email, senha });
      return salvarSessao(resposta);
    } catch (err) {
      const mensagem = err.response?.data?.mensagem || 'Nao foi possivel concluir o cadastro.';
      setErro(mensagem);
      throw err;
    } finally {
      setCarregando(false);
    }
  }

  function sair() {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    setUsuario(null);
  }

  const value = useMemo(
    () => ({
      usuario,
      autenticado: !!usuario,
      carregando,
      erro,
      entrar,
      cadastrar,
      sair,
    }),
    [usuario, carregando, erro]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth deve ser usado dentro de um AuthProvider');
  }
  return context;
}
