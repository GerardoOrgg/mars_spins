const ORDEN_RUEDA = [0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
                     5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26];
const GRADOS_CASILLA = 360 / 37;
const DURACION_GIRO = 4200;
const COLORES = { rojo: '#c0392b', negro: '#1a1a2e', verde: '#059669' };

let saldo = 0;
let color = null;
let ficha = 0;
const elegidos = new Set();
let girando = false;
let casillas = [];
let giroRueda = 0;
let giroPista = 0;

const $ = (id) => document.getElementById(id);
const esperar = (ms) => new Promise(r => setTimeout(r, ms));

function partes(casilla) {
  const [numero, nombreColor] = casilla.split(' - ');
  return { numero, color: nombreColor.toLowerCase() };
}

function mostrarMensaje(texto, tipo = 'info') {
  $('mensaje').textContent = texto;
  $('mensaje').className = 'msg-resultado ' + tipo;
}

function cantidadApuestas() {
  return elegidos.size + (color ? 1 : 0);
}

function totalApuesta() {
  return ficha * cantidadApuestas();
}

function actualizar() {
  const partesDetalle = [];
  if (elegidos.size > 0) {
    partesDetalle.push(elegidos.size + (elegidos.size === 1 ? ' número' : ' números'));
  }
  if (color) {
    partesDetalle.push(color);
  }
  if (partesDetalle.length) {
    $('apuesta').textContent = formatoDinero(totalApuesta());
    $('apuesta-detalle').textContent = partesDetalle.join(' + ') + (ficha ? ' · ' + formatoDinero(ficha) + ' c/u' : ' · elige una ficha');
  } else {
    $('apuesta').textContent = formatoDinero(ficha);
    $('apuesta-detalle').textContent = ficha ? 'Ahora toca un número o un color' : 'Sin apuestas';
  }
  $('btn-girar').disabled = girando || ficha <= 0 || cantidadApuestas() === 0 || totalApuesta() > saldo;
}

function punto(radio, grados) {
  const rad = grados * Math.PI / 180;
  return [radio * Math.sin(rad), -radio * Math.cos(rad)];
}

function dibujarRueda() {
  const R_EXT = 96, R_INT = 66;
  let casillasSvg = '';

  ORDEN_RUEDA.forEach((numero, pos) => {
    const centro = pos * GRADOS_CASILLA;
    const a0 = centro - GRADOS_CASILLA / 2;
    const a1 = centro + GRADOS_CASILLA / 2;
    const [x0, y0] = punto(R_EXT, a0), [x1, y1] = punto(R_EXT, a1);
    const [x2, y2] = punto(R_INT, a1), [x3, y3] = punto(R_INT, a0);
    const relleno = COLORES[partes(casillas[numero]).color];
    casillasSvg += `<path d="M${x0},${y0} A${R_EXT},${R_EXT} 0 0 1 ${x1},${y1} L${x2},${y2}
                     A${R_INT},${R_INT} 0 0 0 ${x3},${y3}Z" fill="${relleno}" stroke="#d9a62c" stroke-width=".6"/>`;
    const [tx, ty] = punto(87, centro);
    casillasSvg += `<text x="${tx}" y="${ty}" transform="rotate(${centro} ${tx} ${ty})" fill="#fff"
                     font-size="8" font-weight="700" font-family="Arial" text-anchor="middle"
                     dominant-baseline="middle">${numero}</text>`;
  });

  const rayos = [0, 90, 180, 270].map(g => {
    const [x, y] = punto(62, g);
    return `<line x1="0" y1="0" x2="${x}" y2="${y}" stroke="url(#oroRueda)" stroke-width="3.5" stroke-linecap="round"/>`;
  }).join('');

  $('rueda').innerHTML = `
    <defs>
      <radialGradient id="maderaRueda" cx="50%" cy="40%" r="65%">
        <stop offset="0" stop-color="#6b3a1f"/><stop offset="1" stop-color="#2b1408"/>
      </radialGradient>
      <linearGradient id="oroRueda" x1="0" y1="0" x2="1" y2="1">
        <stop offset="0" stop-color="#ffe08a"/><stop offset=".5" stop-color="#f5be38"/><stop offset="1" stop-color="#a8740f"/>
      </linearGradient>
    </defs>
    <circle r="108" fill="url(#maderaRueda)" stroke="url(#oroRueda)" stroke-width="4"/>
    <circle r="98" fill="#120d22"/>
    ${casillasSvg}
    <circle r="66" fill="url(#maderaRueda)" stroke="url(#oroRueda)" stroke-width="2"/>
    ${rayos}`;
}

async function animarGiro(numeroGanador) {
  const posicion = ORDEN_RUEDA.indexOf(numeroGanador);

  const objetivo = -posicion * GRADOS_CASILLA;
  const faltante = (((objetivo - giroRueda) % 360) + 360) % 360;
  giroRueda += 4 * 360 + faltante;

  giroPista -= 6 * 360 + (((giroPista % 360) + 360) % 360);

  const rueda = $('rueda'), pista = $('pista'), bolita = $('bolita');
  bolita.classList.remove('cae');
  rueda.style.transition = `transform ${DURACION_GIRO}ms cubic-bezier(.12,.6,.1,1)`;
  pista.style.transition = `transform ${DURACION_GIRO}ms cubic-bezier(.2,.65,.15,1)`;
  rueda.style.transform = `rotate(${giroRueda}deg)`;
  pista.style.transform = `rotate(${giroPista}deg)`;

  await esperar(DURACION_GIRO * 0.72);
  bolita.classList.add('cae');
  await esperar(DURACION_GIRO * 0.28 + 150);
}

function marcarCelda(indice) {
  document.querySelectorAll('.celda.marcada').forEach(el => el.classList.remove('marcada'));
  const celda = $('celda-' + indice);
  if (celda) celda.classList.add('marcada');
}

function mostrarNumero(indice) {
  const p = partes(casillas[indice]);
  const bola = $('bola');
  bola.textContent = p.numero;
  bola.className = 'bola ' + p.color;
  void bola.offsetWidth;
  bola.classList.add('revelar');
}

function pintarHistorial(lista) {
  $('historial').innerHTML = '';
  lista.forEach(casilla => {
    const p = partes(casilla);
    const bolita = document.createElement('span');
    bolita.className = p.color;
    bolita.textContent = p.numero;
    $('historial').appendChild(bolita);
  });
}

function pintarArreglo() {
  $('arreglo').innerHTML = casillas.map((c, i) => {
    const p = partes(c);
    return `<div class="celda ${p.color}" id="celda-${i}" data-indice="${i}">${p.numero}</div>`;
  }).join('');
  document.querySelectorAll('.celda').forEach(celda => {
    celda.addEventListener('click', () => {
      if (girando) return;
      const n = Number(celda.dataset.indice);
      if (elegidos.has(n)) {
        elegidos.delete(n);
      } else {
        elegidos.add(n);
      }
      celda.classList.toggle('elegida', elegidos.has(n));
      actualizar();
    });
  });
}

function mostrarBusqueda(resultado) {
  const numeros = resultado.numerosOrdenados;
  if (!numeros.length) {
    $('busqueda').hidden = true;
    return;
  }
  $('busqueda').hidden = false;
  $('ordenados').innerHTML = numeros.map((n, i) => {
    const p = partes(casillas[n]);
    const clase = i === resultado.posicionEncontrada ? ' encontrado' : '';
    return `<div class="caja ${p.color}${clase}">${n}</div>`;
  }).join('');
  $('busqueda-texto').textContent = resultado.posicionEncontrada >= 0
    ? `¡El ${resultado.indice} está en tus números!`
    : `El ${resultado.indice} no está en tus números`;
}

document.querySelectorAll('.btn-color').forEach(btn => {
  btn.addEventListener('click', () => {
    if (girando) return;
    color = color === btn.dataset.color ? null : btn.dataset.color;
    document.querySelectorAll('.btn-color').forEach(b => b.classList.toggle('activo', b.dataset.color === color));
    actualizar();
  });
});

document.querySelectorAll('.chip').forEach(boton => {
  boton.addEventListener('click', () => {
    if (girando) return;
    const valor = Number(boton.dataset.valor);
    if ((ficha + valor) * Math.max(1, cantidadApuestas()) > saldo) {
      mostrarMensaje('No te alcanza el saldo para esa ficha', 'warn');
      return;
    }
    ficha += valor;
    document.querySelectorAll('.chip').forEach(c => c.classList.toggle('activa', c === boton));
    actualizar();
  });
});

$('btn-limpiar').addEventListener('click', () => {
  if (girando) return;
  elegidos.clear();
  color = null;
  ficha = 0;
  document.querySelectorAll('.chip').forEach(c => c.classList.remove('activa'));
  document.querySelectorAll('.celda.elegida').forEach(c => c.classList.remove('elegida'));
  document.querySelectorAll('.btn-color').forEach(b => b.classList.remove('activo'));
  actualizar();
});

$('btn-girar').addEventListener('click', async () => {
  if (totalApuesta() > saldo) {
    mostrarMensaje('No te alcanza el saldo para esa apuesta', 'warn');
    return;
  }
  girando = true;
  actualizar();
  mostrarMensaje('No va más... ¡girando!');
  $('bola').textContent = '?';
  $('bola').className = 'bola espera';

  let resultado;
  try {
    resultado = await api('/api/ruleta/girar', { color, numeros: [...elegidos], monto: ficha });
  } catch (err) {
    girando = false;
    actualizar();
    mostrarMensaje(err.message, 'warn');
    return;
  }

  await animarGiro(resultado.indice);

  girando = false;
  mostrarNumero(resultado.indice);
  marcarCelda(resultado.indice);
  pintarHistorial(resultado.historial);
  mostrarBusqueda(resultado);
  saldo = resultado.saldo;
  mostrarSaldo(saldo);

  const salio = `Salió el ${resultado.casilla}`;
  if (resultado.gano) {
    mostrarMensaje(`${salio} · ¡Ganaste ${formatoDinero(resultado.ganancia)}!`);
  } else {
    mostrarMensaje(`${salio} · Perdiste ${formatoDinero(resultado.apuesta)}`, 'warn');
  }
  actualizar();
});

(async () => {
  try {
    const [cuenta, arreglo, historial] = await Promise.all([
      cargarCuenta(), api('/api/ruleta/casillas'), api('/api/ruleta/historial')
    ]);
    saldo = cuenta.saldo;
    casillas = arreglo;
    dibujarRueda();
    pintarArreglo();
    pintarHistorial(historial);
  } catch (err) {
    mostrarMensaje(err.message, 'warn');
  }
  actualizar();
})();

mostrarReglas('ruleta', 'Ruleta', [
  'Toca las fichas para armar tu apuesta por número o color: se van sumando (por ejemplo 500 + 500 = 1,000).',
  'Toca uno o varios números: si sale uno de los tuyos, ganas 36 veces la ficha.',
  'También puedes apostar a rojo o negro: si atinas, ganas 2 veces la ficha.',
  'Cada número y el color cuentan como una apuesta: se cobra una ficha por cada una.',
  'El 0 es verde: no cuenta como rojo ni negro.'
]);
