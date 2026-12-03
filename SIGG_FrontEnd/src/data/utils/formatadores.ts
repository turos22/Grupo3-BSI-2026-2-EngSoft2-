// "18999998888" → "(18) 99999-8888"; "1833334444" → "(18) 3333-4444"; outros formatos voltam como vieram
export function formatarTelefone(telefone: string): string {
  const numeros = telefone.replace(/\D/g, '')
  if (numeros.length === 11) return `(${numeros.slice(0, 2)}) ${numeros.slice(2, 7)}-${numeros.slice(7)}`
  if (numeros.length === 10) return `(${numeros.slice(0, 2)}) ${numeros.slice(2, 6)}-${numeros.slice(6)}`
  return telefone
}

// Máscara de digitação: aplica o formato aos poucos, conforme os dígitos chegam (máximo 11)
// "18" → "(18"; "183916" → "(18) 3916"; "1839162262" → "(18) 3916-2262"; "18999998888" → "(18) 99999-8888"
export function mascaraTelefone(valor: string): string {
  const numeros = valor.replace(/\D/g, '').slice(0, 11)
  if (numeros.length === 0) return ''
  if (numeros.length <= 2) return `(${numeros}`
  if (numeros.length <= 6) return `(${numeros.slice(0, 2)}) ${numeros.slice(2)}`
  if (numeros.length <= 10) return `(${numeros.slice(0, 2)}) ${numeros.slice(2, 6)}-${numeros.slice(6)}`
  return `(${numeros.slice(0, 2)}) ${numeros.slice(2, 7)}-${numeros.slice(7)}`
}

export function formatarMoeda(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export function formatarCpf(cpf: string): string {
  const numeros = cpf.replace(/\D/g, '')
  if (numeros.length !== 11) return cpf
  return `${numeros.slice(0, 3)}.${numeros.slice(3, 6)}.${numeros.slice(6, 9)}-${numeros.slice(9)}`
}

export function formatarReferencia(mes: number, ano: number): string {
  return `${String(mes).padStart(2, '0')}/${ano}`
}

export function formatarCpfParcial(digitos: string): string {
  const numeros = digitos.replace(/\D/g, '').slice(0, 11)
  const partes = [numeros.slice(0, 3), numeros.slice(3, 6), numeros.slice(6, 9)].filter(Boolean)
  const resto = numeros.slice(9)
  return partes.join('.') + (resto ? `-${resto}` : '')
}
