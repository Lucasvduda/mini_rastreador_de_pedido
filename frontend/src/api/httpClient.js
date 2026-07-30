import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

/**
 * Instancia central do axios usada por todos os servicos de API.
 *
 * Centralizar a configuracao (baseURL, interceptors) aqui evita duplicar
 * logica de autenticacao/erros em cada arquivo de servico.
 */
const httpClient = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Anexa automaticamente o token JWT (quando existir) em toda requisicao.
httpClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Se o backend responder 401 (token invalido/expirado), limpa a sessao local
// e redireciona para o login, evitando telas "quebradas" para o usuario.
httpClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('usuario');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default httpClient;
