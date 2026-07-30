import httpClient from './httpClient';

/**
 * Cadastra um novo usuario.
 * @param {{nome: string, email: string, senha: string}} dados
 */
export function registrar(dados) {
  return httpClient.post('/auth/registrar', dados).then((res) => res.data);
}

/**
 * Autentica um usuario existente.
 * @param {{email: string, senha: string}} dados
 */
export function login(dados) {
  return httpClient.post('/auth/login', dados).then((res) => res.data);
}
