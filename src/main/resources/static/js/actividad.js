async function iniciar() {
  await cargarCuenta();
  const datos = await api('/api/actividad');

  let segundos = datos.segundos;
  document.getElementById('tiempo').textContent = formatoTiempo(segundos);
  setInterval(() => {
    segundos++;
    document.getElementById('tiempo').textContent = formatoTiempo(segundos);
  }, 1000);

  const balance = datos.ganado - datos.apostado;
  document.getElementById('jugadas').textContent = datos.jugadas;
  document.getElementById('victorias').textContent = datos.victorias;
  document.getElementById('derrotas').textContent = datos.derrotas;
  document.getElementById('apostado').textContent = formatoDinero(datos.apostado);
  document.getElementById('ganado').textContent = formatoDinero(datos.ganado);
  const celda = document.getElementById('balance');
  celda.textContent = (balance > 0 ? '+' : balance < 0 ? '-' : '') + formatoDinero(Math.abs(balance));
  celda.className = balance < 0 ? 'negativo' : 'positivo';

  let mensaje = 'Aquí verás cuánto apuestas y cuánto ganas. Recuerda que todo es dinero ficticio.';
  if (datos.jugadas > 0 && balance < 0) {
    mensaje = `Llevas ${formatoDinero(-balance)} perdidos. Por suerte es dinero ficticio; con dinero real, eso saldría de tu bolsillo.`;
  } else if (datos.jugadas > 0) {
    mensaje = 'Vas ganando, pero a la larga la casa siempre tiene ventaja. No lo tomes como una forma de ganar dinero.';
  }
  document.getElementById('mensaje').textContent = mensaje;

  document.getElementById('sin-partidas').hidden = datos.partidas.length > 0;
  document.getElementById('historial').innerHTML = datos.partidas.map(p => {
    const clase = p.resultado === 'Gano' ? 'positivo' : p.resultado === 'Perdio' ? 'negativo' : '';
    const texto = p.resultado === 'Gano' ? 'Ganó' : p.resultado === 'Perdio' ? 'Perdió' : 'Empate';
    return `<tr><td>${p.fecha}</td><td>${p.juego}</td><td>${formatoDinero(p.apuesta)}</td><td>${formatoDinero(p.ganancia)}</td><td class="${clase}">${texto}</td></tr>`;
  }).join('');
}

iniciar();
