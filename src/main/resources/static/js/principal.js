const CONSEJOS = [
  'ponte un límite de tiempo antes de empezar a jugar.',
  'a la larga, la casa siempre tiene ventaja: en la ruleta regresa en promedio $97 de cada $100 apostados.',
  'no intentes recuperar lo que perdiste apostando más.',
  'jugar debe ser una diversión, no una forma de ganar dinero.',
  'si apostar te causa estrés o problemas, pide ayuda.'
];

let espera = 0;

function pintarFichas(cuenta) {
  const tarjeta = document.getElementById('fichas-gratis');
  tarjeta.hidden = cuenta.saldo >= 10 || cuenta.rol === 'admin';
  espera = cuenta.esperaFichas;
  actualizarEspera();
}

function actualizarEspera() {
  const boton = document.getElementById('btn-fichas');
  const texto = document.getElementById('fichas-texto');
  if (espera > 0) {
    texto.textContent = `Podrás recoger 500 fichas gratis en ${formatoTiempo(espera)}`;
    boton.disabled = true;
  } else {
    texto.textContent = 'Ya puedes recoger 500 fichas gratis';
    boton.disabled = false;
  }
}

document.getElementById('btn-fichas').addEventListener('click', async () => {
  try {
    const cuenta = await api('/api/cuenta/fichas', {});
    mostrarSaldo(cuenta.saldo);
    pintarFichas(cuenta);
  } catch (e) {
    document.getElementById('fichas-texto').textContent = e.message;
  }
});

setInterval(() => {
  if (espera > 0) {
    espera--;
    actualizarEspera();
  }
}, 1000);

async function iniciar() {
  document.getElementById('consejo').textContent = CONSEJOS[Math.floor(Math.random() * CONSEJOS.length)];
  const cuenta = await cargarCuenta();
  document.getElementById('link-admin').hidden = cuenta.rol !== 'admin';
  pintarFichas(cuenta);

  const config = await api('/api/juegos');
  config.juegos.forEach((juego, i) => {
    const boton = document.querySelector(`[data-juego="${juego}"]`);
    if (boton && !config.activos[i]) {
      boton.disabled = true;
      boton.textContent = 'No disponible';
      boton.closest('.game-card').classList.add('proximamente');
    }
  });
}

iniciar();
