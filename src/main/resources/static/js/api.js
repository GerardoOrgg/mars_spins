const MINUTOS_AVISO = 30;

async function api(url, datos) {
  const opciones = { method: datos === undefined ? 'GET' : 'POST', headers: {} };
  if (datos !== undefined) {
    opciones.headers['Content-Type'] = 'application/json';
    opciones.body = JSON.stringify(datos);
  }

  let respuesta;
  try {
    respuesta = await fetch(url, opciones);
  } catch (e) {
    throw new Error('No hay conexion con el servidor. ¿Esta corriendo Spring Boot?');
  }

  if (respuesta.status === 401) {
    window.location.href = 'login.html';
    throw new Error('Inicia sesion para continuar');
  }

  const cuerpo = respuesta.status === 204 ? null : await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    throw new Error((cuerpo && cuerpo.error) || 'Ocurrio un error en el servidor');
  }
  return cuerpo;
}

function formatoDinero(cantidad) {
  const decimales = Number.isInteger(cantidad) ? 0 : 2;
  return '$' + cantidad.toLocaleString('es-MX', {
    minimumFractionDigits: decimales,
    maximumFractionDigits: 2
  });
}

function mostrarSaldo(saldo) {
  document.querySelectorAll('.balance-val').forEach(el => {
    el.textContent = formatoDinero(saldo);
  });
}

async function cargarCuenta() {
  const cuenta = await api('/api/cuenta');
  mostrarSaldo(cuenta.saldo);
  document.querySelectorAll('[data-usuario]').forEach(el => {
    el.textContent = cuenta.nombre;
  });
  iniciarReloj();
  return cuenta;
}

async function cerrarSesion() {
  await api('/api/logout', {});
  window.location.href = 'login.html';
}

function formatoTiempo(segundos) {
  const h = Math.floor(segundos / 3600);
  const m = Math.floor((segundos % 3600) / 60);
  const s = segundos % 60;
  const dos = (n) => String(n).padStart(2, '0');
  return h > 0 ? `${h}:${dos(m)}:${dos(s)}` : `${dos(m)}:${dos(s)}`;
}

function abrirModal(html) {
  const fondo = document.createElement('div');
  fondo.className = 'modal-fondo';
  fondo.innerHTML = `<div class="modal">${html}</div>`;
  document.body.appendChild(fondo);
  return fondo;
}

function avisoDescanso(minutos) {
  const fondo = abrirModal(`
    <h2>Llevas ${minutos} minutos jugando</h2>
    <p>Es un buen momento para tomar un descanso: levántate, toma agua y despeja la mente.</p>
    <p>Recuerda que Mars Spins es solo entretenimiento y el dinero es ficticio.</p>
    <div class="botones">
      <button class="btn-gold" data-cerrar>Seguir jugando</button>
      <button class="btn-salir" onclick="window.location.href='actividad.html'">Ver mi actividad</button>
    </div>`);
  fondo.querySelector('[data-cerrar]').addEventListener('click', () => fondo.remove());
}

let relojIniciado = false;

async function iniciarReloj() {
  const lugar = document.querySelector('.nav-right');
  if (relojIniciado || !lugar) return;
  relojIniciado = true;

  let segundos = await api('/api/tiempo');
  let avisos = Math.floor(segundos / (MINUTOS_AVISO * 60));

  const chip = document.createElement('div');
  chip.className = 'reloj-chip';
  chip.title = 'Tiempo de esta sesión';
  lugar.prepend(chip);

  const pintar = () => { chip.textContent = '⏱ ' + formatoTiempo(segundos); };
  pintar();
  setInterval(() => {
    segundos++;
    pintar();
    const vueltas = Math.floor(segundos / (MINUTOS_AVISO * 60));
    if (vueltas > avisos) {
      avisos = vueltas;
      avisoDescanso(vueltas * MINUTOS_AVISO);
    }
  }, 1000);
}

function mostrarReglas(juego, titulo, reglas) {
  const html = `
    <h2>Reglas: ${titulo}</h2>
    <ul>${reglas.map(r => `<li>${r}</li>`).join('')}</ul>
    <p>Todo se juega con dinero ficticio.</p>
    <div class="botones"><button class="btn-gold" data-cerrar>Entendido, a jugar</button></div>`;

  const abrir = () => {
    const fondo = abrirModal(html);
    fondo.querySelector('[data-cerrar]').addEventListener('click', () => fondo.remove());
  };

  const boton = document.createElement('button');
  boton.className = 'btn-reglas';
  boton.textContent = 'Reglas';
  boton.addEventListener('click', abrir);
  const izquierda = document.querySelector('.nav-left');
  if (izquierda) izquierda.appendChild(boton);

  let yaVistas = false;
  try { yaVistas = sessionStorage.getItem('reglas-' + juego) === 'si'; } catch (e) {}
  if (!yaVistas) {
    abrir();
    try { sessionStorage.setItem('reglas-' + juego, 'si'); } catch (e) {}
  }
}

document.addEventListener('DOMContentLoaded', () => {
  const aviso = document.createElement('div');
  aviso.className = 'aviso-ficticio';
  aviso.textContent = 'Todo el dinero de Mars Spins es ficticio: no tiene valor real, no se compra ni se canjea.';
  document.body.appendChild(aviso);
});
