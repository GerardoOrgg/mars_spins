const DIBUJO = {
  cereza: '🍒',
  limon: '🍋',
  campana: '🔔',
  estrella: '⭐',
  siete: '<span class="siete">7</span>'
};

let saldo = 0;
let ficha = 0;
let jugando = false;
let simbolos = [];
let pagos = [];

const $ = (id) => document.getElementById(id);
const esperar = (ms) => new Promise(r => setTimeout(r, ms));

function mostrarMensaje(texto, tipo = 'info') {
  $('mensaje').textContent = texto;
  $('mensaje').className = 'msg-resultado ' + tipo;
}

function actualizar() {
  $('apuesta').textContent = formatoDinero(ficha);
  $('btn-jugar').disabled = jugando || ficha <= 0 || ficha > saldo;
}

function pintarTabla(ganador) {
  let html = simbolos.map((s, i) => {
    const clase = i === ganador ? ' gana' : '';
    return `<div class="fila-pago${clase}"><span>${DIBUJO[s]} ${DIBUJO[s]} ${DIBUJO[s]}</span><b>${pagos[i]}x</b></div>`;
  }).join('');
  html += '<div class="fila-pago"><small>Dos iguales</small><small>Recuperas tu apuesta</small></div>';
  $('tabla').innerHTML = html;
}

function ponerSimbolo(i, nombre) {
  $('rodillo-' + i).innerHTML = `<span>${DIBUJO[nombre]}</span>`;
}

async function animarRodillos(rodillos) {
  const vueltas = setInterval(() => {
    for (let i = 0; i < 3; i++) {
      if ($('rodillo-' + i).classList.contains('girando')) {
        ponerSimbolo(i, simbolos[Math.floor(Math.random() * simbolos.length)]);
      }
    }
  }, 70);

  for (let i = 0; i < 3; i++) {
    $('rodillo-' + i).classList.remove('gana', 'para');
    $('rodillo-' + i).classList.add('girando');
  }
  for (let i = 0; i < 3; i++) {
    await esperar(i === 0 ? 900 : 450);
    const r = $('rodillo-' + i);
    r.classList.remove('girando');
    ponerSimbolo(i, simbolos[rodillos[i]]);
    r.classList.add('para');
  }
  clearInterval(vueltas);
}

async function jugar() {
  if (jugando) return;
  jugando = true;
  actualizar();
  mostrarMensaje('Girando...');

  let resultado;
  try {
    resultado = await api('/api/tragamonedas/jugar', { monto: ficha });
  } catch (e) {
    mostrarMensaje(e.message, 'warn');
    jugando = false;
    actualizar();
    return;
  }

  mostrarSaldo(saldo - resultado.apuesta);
  await animarRodillos(resultado.rodillos);

  const r = resultado.rodillos;
  const tres = r[0] === r[1] && r[1] === r[2];
  if (tres) {
    for (let i = 0; i < 3; i++) $('rodillo-' + i).classList.add('gana');
    pintarTabla(r[0]);
    mostrarMensaje(`¡Tres iguales! Ganaste ${formatoDinero(resultado.ganancia)}`);
  } else if (resultado.ganancia > 0) {
    pintarTabla(-1);
    mostrarMensaje('Dos iguales: recuperas tu apuesta');
  } else {
    pintarTabla(-1);
    mostrarMensaje(`Sin premio · Perdiste ${formatoDinero(resultado.apuesta)}`, 'warn');
  }

  saldo = resultado.saldo;
  mostrarSaldo(saldo);
  jugando = false;
  actualizar();
}

document.querySelectorAll('.chip').forEach(chip => {
  chip.addEventListener('click', () => {
    if (jugando) return;
    const valor = Number(chip.dataset.valor);
    if (ficha + valor > saldo) {
      mostrarMensaje('No te alcanza el saldo para esa ficha', 'warn');
      return;
    }
    document.querySelectorAll('.chip').forEach(c => c.classList.remove('activa'));
    chip.classList.add('activa');
    ficha += valor;
    actualizar();
  });
});

$('btn-limpiar').addEventListener('click', () => {
  if (jugando) return;
  ficha = 0;
  document.querySelectorAll('.chip').forEach(c => c.classList.remove('activa'));
  actualizar();
});

$('btn-jugar').addEventListener('click', jugar);

async function iniciar() {
  try {
    const [cuenta, listaSimbolos, listaPagos] = await Promise.all([
      cargarCuenta(), api('/api/tragamonedas/simbolos'), api('/api/tragamonedas/pagos')
    ]);
    saldo = cuenta.saldo;
    simbolos = listaSimbolos;
    pagos = listaPagos;
    pintarTabla(-1);
    actualizar();
  } catch (e) {
    mostrarMensaje(e.message, 'warn');
  }
}

iniciar();

mostrarReglas('tragamonedas', 'Tragamonedas', [
  'Toca las fichas para armar tu apuesta (se van sumando) y presiona Jugar.',
  'Si los 3 rodillos salen iguales, ganas según la tabla de premios.',
  'Si salen 2 iguales, recuperas tu ficha.',
  'Si no sale ninguno igual, pierdes la ficha.'
]);
