const PUNTOS = {
  1: [4],
  2: [0, 8],
  3: [0, 4, 8],
  4: [0, 2, 6, 8],
  5: [0, 2, 4, 6, 8],
  6: [0, 2, 3, 5, 6, 8]
};

let saldo = 0;
let ficha = 0;
let apuesta = null;
let tirando = false;

const $ = (id) => document.getElementById(id);
const esperar = (ms) => new Promise(r => setTimeout(r, ms));

function mostrarMensaje(texto, tipo = 'info') {
  $('mensaje').textContent = texto;
  $('mensaje').className = 'msg-resultado ' + tipo;
}

function actualizar() {
  $('apuesta').textContent = formatoDinero(ficha);
  $('btn-tirar').disabled = tirando || !apuesta || ficha <= 0 || ficha > saldo;
}

function pintarDado(id, valor) {
  let html = '';
  for (let i = 0; i < 9; i++) {
    html += `<span class="punto${PUNTOS[valor].includes(i) ? ' ver' : ''}"></span>`;
  }
  $(id).innerHTML = html;
}

function pintarGrafica(veces, ultima) {
  let mayor = 1;
  for (let s = 2; s <= 12; s++) mayor = Math.max(mayor, veces[s]);
  let barras = '';
  let sumas = '';
  for (let s = 2; s <= 12; s++) {
    const alto = Math.round(veces[s] / mayor * 120);
    barras += `<div class="barra-col${s === ultima ? ' ultima' : ''}"><span class="barra-num">${veces[s]}</span><div class="barra" style="height:${alto}px"></div></div>`;
    sumas += `<span>${s}</span>`;
  }
  $('barras').innerHTML = barras;
  $('sumas').innerHTML = sumas;
}

async function animarDados(d1, d2) {
  $('dado-1').classList.add('rodando');
  $('dado-2').classList.add('rodando');
  $('suma').textContent = '?';
  for (let i = 0; i < 10; i++) {
    pintarDado('dado-1', 1 + Math.floor(Math.random() * 6));
    pintarDado('dado-2', 1 + Math.floor(Math.random() * 6));
    await esperar(90);
  }
  $('dado-1').classList.remove('rodando');
  $('dado-2').classList.remove('rodando');
  pintarDado('dado-1', d1);
  pintarDado('dado-2', d2);
  $('suma').textContent = d1 + d2;
}

async function tirar() {
  if (tirando) return;
  tirando = true;
  actualizar();
  mostrarMensaje('Tirando...');

  let resultado;
  try {
    resultado = await api('/api/dados/tirar', { apuesta, monto: ficha });
  } catch (e) {
    mostrarMensaje(e.message, 'warn');
    tirando = false;
    actualizar();
    return;
  }

  mostrarSaldo(saldo - resultado.apuesta);
  await animarDados(resultado.dado1, resultado.dado2);
  pintarGrafica(resultado.vecesSalio, resultado.suma);

  if (resultado.ganancia > 0) {
    mostrarMensaje(`Salió ${resultado.suma} · ¡Ganaste ${formatoDinero(resultado.ganancia)}!`);
  } else {
    mostrarMensaje(`Salió ${resultado.suma} · Perdiste ${formatoDinero(resultado.apuesta)}`, 'warn');
  }

  saldo = resultado.saldo;
  mostrarSaldo(saldo);
  tirando = false;
  actualizar();
}

document.querySelectorAll('.btn-opcion').forEach(btn => {
  btn.addEventListener('click', () => {
    if (tirando) return;
    document.querySelectorAll('.btn-opcion').forEach(b => b.classList.remove('activo'));
    btn.classList.add('activo');
    apuesta = btn.dataset.apuesta;
    actualizar();
  });
});

document.querySelectorAll('.chip').forEach(chip => {
  chip.addEventListener('click', () => {
    if (tirando) return;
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
  if (tirando) return;
  ficha = 0;
  document.querySelectorAll('.chip').forEach(c => c.classList.remove('activa'));
  actualizar();
});

$('btn-tirar').addEventListener('click', tirar);

async function iniciar() {
  pintarDado('dado-1', 5);
  pintarDado('dado-2', 2);
  try {
    const [cuenta, veces] = await Promise.all([cargarCuenta(), api('/api/dados/veces')]);
    saldo = cuenta.saldo;
    pintarGrafica(veces, -1);
    actualizar();
  } catch (e) {
    mostrarMensaje(e.message, 'warn');
  }
}

iniciar();

mostrarReglas('dados', 'Dados', [
  'Elige bajo, siete o alto y toca las fichas para armar tu apuesta (se van sumando).',
  'Se tiran 2 dados y se suman.',
  'Bajo (2 a 6) y alto (8 a 12) pagan 2 veces la ficha.',
  'Siete paga 5 veces la ficha.'
]);
