const creators = [
  { id: 'lia', name: 'Lia Campos', handle: 'liacampos', bio: 'Interfaces para ouvir com os olhos.', color: '#9176df', initials: 'LC', points: 128 },
  { id: 'rafa', name: 'Rafa Nunes', handle: 'rafanunes', bio: 'Mapas, movimento e caminhos de volta.', color: '#cc824e', initials: 'RN', points: 96 },
  { id: 'bia', name: 'Bia Torres', handle: 'biatorres', bio: 'Ferramentas pequenas para o dia a dia.', color: '#70a788', initials: 'BT', points: 72 },
  { id: 'leo', name: 'Léo Dias', handle: 'leodias', bio: 'Brincando com tempo, luz e cor.', color: '#6b98d3', initials: 'LD', points: 54 }
];

const clips = [
  { id: 'vespera', app: 'Véspera', title: 'Sintonia fina', tag: 'Som', art: 'orbit', duration: 12, color: '#b7a1ff', creator: 'lia', likes: 28, note: 'Um dial que responde como um rádio de mesa. A luz acompanha cada mudança de frequência.' },
  { id: 'deriva', app: 'Deriva', title: 'O mapa se abre', tag: 'Gestos', art: 'map', duration: 9, color: '#e4ac6a', creator: 'rafa', likes: 22, note: 'O mapa ganha espaço quando o usuário puxa o trajeto. A linha mantém o destino à vista.' },
  { id: 'dobra', app: 'Dobra', title: 'Da ideia ao cartão', tag: 'Organização', art: 'paper', duration: 11, color: '#a4caaa', creator: 'bia', likes: 19, note: 'Entre o rascunho e a coleção, o cartão muda de escala para mostrar de onde veio.' },
  { id: 'pulso', app: 'Pulso', title: 'Um minuto de pausa', tag: 'Movimento', art: 'pulse', duration: 10, color: '#f7a7b0', creator: 'leo', likes: 16, note: 'Um indicador de tempo que respira. A transição continua compreensível com movimento reduzido.' },
  { id: 'noite', app: 'Noite', title: 'Harmonia em camadas', tag: 'Som', art: 'spectrum', duration: 13, color: '#86a6e8', creator: 'lia', likes: 12, note: 'Faixas de cor revelam a mistura de quatro canais em um único controle.' },
  { id: 'lume', app: 'Lume', title: 'Coleção de luz', tag: 'Movimento', art: 'light', duration: 8, color: '#eed197', creator: 'leo', likes: 9, note: 'Feixes se abrem conforme a seleção avança, sem esconder o controle principal.' }
];

const openingComments = {
  vespera: [
    { name: 'Bia Torres', initials: 'BT', color: '#70a788', text: 'O brilho no dial deixa claro que ele ainda está respondendo ao gesto.' }
  ]
};
