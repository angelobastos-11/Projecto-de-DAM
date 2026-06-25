import axios from 'axios'

// Usa o proxy do Vite (configurado em vite.config.js)
const SERVER_URL = '/api/anunciosloc'

// Helper para enviar envelope SOAP (formato compatível com o servidor)
async function callSoapOperation(operation, xmlBody) {
  const soapEnvelope = `<?xml version="1.0" encoding="UTF-8"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:tns="http://server.anunciosloc.com/">
  <soap:Body>
    <tns:${operation}>
      ${xmlBody}
    </tns:${operation}>
  </soap:Body>
</soap:Envelope>`

  const response = await axios.post(SERVER_URL, soapEnvelope, {
    headers: { 'Content-Type': 'text/xml' }
  })
  return response.data
}

export default {
  async listarInfraestruturas(lat, lon, k) {
  const xml = `<lat>${lat}</lat><lon>${lon}</lon><k>${k}</k>`
  const resultXml = await callSoapOperation('listarInfraestruturas', xml)

  const parser = new DOMParser()
  const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
  // Agora captura todos os elementos <item> que representam as infraestruturas
  const items = xmlDoc.getElementsByTagName('item')
  const infraList = []
  for (let item of items) {
    const id = item.getElementsByTagName('id')[0]?.textContent || ''
    const nome = item.getElementsByTagName('nome')[0]?.textContent || ''
    const capacidade = parseInt(item.getElementsByTagName('capacidade')[0]?.textContent || 0)
    const conexoesAtuais = parseInt(item.getElementsByTagName('conexoesAtuais')[0]?.textContent || 0)
    const premioEntrega = parseInt(item.getElementsByTagName('premioEntrega')[0]?.textContent || 0)
    const totalAnuncios = parseInt(item.getElementsByTagName('totalAnuncios')[0]?.textContent || 0)
    const totalEntregas = parseInt(item.getElementsByTagName('totalEntregas')[0]?.textContent || 0)
    infraList.push({ id, nome, capacidade, conexoesAtuais, premioEntrega, totalAnuncios, totalEntregas })
  }
  return infraList
},

 async criarLocal(local) {
    const xml = `<local>
      <nome>${local.nome}</nome>
      <coordenadas>
        <latitude>${local.latitude}</latitude>
        <longitude>${local.longitude}</longitude>
      </coordenadas>
      <infraestruturaId>${local.infraestruturaId}</infraestruturaId>
    </local>`
    await callSoapOperation('criarLocal', xml)
    return true
  },

  // Para listar locais de uma infra 
   async listarLocaisDaInfra(infraId) {
    const xml = `<infraId>${infraId}</infraId>`
    const resultXml = await callSoapOperation('listarLocais', xml)
    const parser = new DOMParser()
    const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
    const items = xmlDoc.getElementsByTagName('item')
    const locais = []
    for (let item of items) {
      const nome = item.getElementsByTagName('nome')[0]?.textContent || ''
      const latitude = parseFloat(item.getElementsByTagName('latitude')[0]?.textContent || 0)
      const longitude = parseFloat(item.getElementsByTagName('longitude')[0]?.textContent || 0)
      const infraIdResp = item.getElementsByTagName('infraestruturaId')[0]?.textContent || ''
      locais.push({ nome, coordenadas: `${latitude}, ${longitude}`, infraestruturaId: infraIdResp })
    }
    return locais
    },

    async listarUtilizadores() {
      const resultXml = await callSoapOperation('listarUtilizadores', '')
      const parser = new DOMParser()
      const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
      const returnText = xmlDoc.getElementsByTagName('return')[0]?.textContent || ''
      if (!returnText) return []
      const innerXml = returnText.replace(/&lt;/g, '<').replace(/&gt;/g, '>')
      const usersDoc = parser.parseFromString(innerXml, 'text/xml')
      const userNodes = usersDoc.getElementsByTagName('utilizador')
      const utilizadores = []
      for (let node of userNodes) {
        const email = node.getElementsByTagName('email')[0]?.textContent || ''
        const saldo = parseInt(node.getElementsByTagName('saldo')[0]?.textContent || 0)
        utilizadores.push({ email, saldo })
      }
      return utilizadores
  },

  async obterInfoInfraestrutura(infraId) {
  const xml = `<infraId>${infraId}</infraId>`
  const resultXml = await callSoapOperation('obterInfoInfraestrutura', xml)
  // Extrai o conteúdo do <return> (XML escapado)
  const parser = new DOMParser()
  const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
  const returnText = xmlDoc.getElementsByTagName('return')[0]?.textContent || ''
  return returnText.replace(/&lt;/g, '<').replace(/&gt;/g, '>')
},

async clearAll() {
  await callSoapOperation('clearAll', '')
},

async ping() {
  const resultXml = await callSoapOperation('ping', '')
  const parser = new DOMParser()
  const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
  const returnNode = xmlDoc.getElementsByTagName('return')[0]
  return returnNode ? returnNode.textContent : ''
},
  async listarMensagens() {
    const resultXml = await callSoapOperation('listarTodasMensagens', '')
    const parser = new DOMParser()
    const xmlDoc = parser.parseFromString(resultXml, 'text/xml')
    const returnText = xmlDoc.getElementsByTagName('return')[0]?.textContent || ''
    if (!returnText) return []
    const innerXml = returnText.replace(/&lt;/g, '<').replace(/&gt;/g, '>')
    const msgsDoc = parser.parseFromString(innerXml, 'text/xml')
    const msgNodes = msgsDoc.getElementsByTagName('mensagem')
    const mensagens = []
    for (let node of msgNodes) {
      const conteudo = node.getElementsByTagName('conteudo')[0]?.textContent || ''
      const autorEmail = node.getElementsByTagName('autorEmail')[0]?.textContent || ''
      const localNome = node.getElementsByTagName('localNome')[0]?.textContent || ''
      const dataPublicacao = node.getElementsByTagName('dataPublicacao')[0]?.textContent || ''
      const pontosPremio = parseInt(node.getElementsByTagName('pontosPremio')[0]?.textContent || 0)
      mensagens.push({ id: Math.random(), conteudo, autorEmail, localNome, dataPublicacao, pontosPremio })
    }
    return mensagens
  }
}