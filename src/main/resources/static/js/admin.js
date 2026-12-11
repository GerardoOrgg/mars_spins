const $ = (id) => document.getElementById(id);

function mostrarError(e) {
  $('error').textContent = e.message;
}

function pintarUsuarios(lista) {
  $('usuarios').innerHTML = lista.map(u => {
    const estado = u.suspendida ? '<span class="estado suspendida">Suspendida</span>' : '<span class="estado activa">Activa</span>';
    const acciones = u.rol === 'admin' ? 'Administrador' :
      `<button class="btn-chico" data-suspender="${u.id}">${u.suspendida ? 'Reactivar' : 'Suspender'}</button>` +
      `<button class="btn-chico peligro" data-eliminar="${u.id}" data-nombre="${u.nombre}">Eliminar</button>`;
    return `<tr><td>${u.id}</td><td>${u.nombre}</td><td>${u.correo}</td><td>${u.fechaRegistro.split('-').reverse().join('/')}</td>` +
      `<td>${formatoDinero(u.saldo)}</td><td>${u.partidas}</td><td>${estado}</td><td>${acciones}</td></tr>`;
  }).join('');
}

function pintarConfiguracion(config) {
  $('saldo-inicial').value = config.saldoInicial;
  $('juegos').innerHTML = config.juegos.map((juego, i) =>
    `<button class="btn-chico ${config.activos[i] ? 'activo' : ''}" data-juego="${juego}">` +
    `${juego.charAt(0).toUpperCase() + juego.slice(1)}: ${config.activos[i] ? 'Activo' : 'Desactivado'}</button>`
  ).join('');
}

async function pintarReportes() {
  const r = await api('/api/admin/reportes');
  $('r-usuarios').textContent = r.usuarios;
  $('r-suspendidos').textContent = r.suspendidos;
  $('r-sesiones').textContent = r.iniciosDeSesion;
  $('r-partidas').textContent = r.partidas;
  $('r-apostado').textContent = formatoDinero(r.apostado);
  $('r-ganado').textContent = formatoDinero(r.ganado);
  const mayor = Math.max(1, ...r.partidasPorJuego);
  $('r-juegos').innerHTML = r.juegos.map((juego, i) =>
    `<div class="barra-juego"><span>${juego}</span><div class="pista"><div class="relleno" style="width:${r.partidasPorJuego[i] / mayor * 100}%"></div></div><b>${r.partidasPorJuego[i]}</b></div>`
  ).join('');
}

$('usuarios').addEventListener('click', async (e) => {
  const suspender = e.target.dataset.suspender;
  const eliminar = e.target.dataset.eliminar;
  try {
    if (suspender) {
      pintarUsuarios(await api('/api/admin/suspender', { id: Number(suspender) }));
      pintarReportes();
    }
    if (eliminar) {
      const fondo = abrirModal(`
        <h2>Eliminar cuenta</h2>
        <p>¿Seguro que quieres eliminar la cuenta de <b>${e.target.dataset.nombre}</b>? No se puede deshacer.</p>
        <div class="botones">
          <button class="btn-gold" data-si>Sí, eliminar</button>
          <button class="btn-salir" data-no>Cancelar</button>
        </div>`);
      fondo.querySelector('[data-no]').addEventListener('click', () => fondo.remove());
      fondo.querySelector('[data-si]').addEventListener('click', async () => {
        fondo.remove();
        try {
          pintarUsuarios(await api('/api/admin/eliminar', { id: Number(eliminar) }));
          pintarReportes();
        } catch (err) {
          mostrarError(err);
        }
      });
    }
  } catch (err) {
    mostrarError(err);
  }
});

$('juegos').addEventListener('click', async (e) => {
  const juego = e.target.dataset.juego;
  if (!juego) return;
  try {
    pintarConfiguracion(await api('/api/admin/juego', { juego }));
  } catch (err) {
    mostrarError(err);
  }
});

$('form-saldo').addEventListener('submit', async (e) => {
  e.preventDefault();
  $('ok-saldo').textContent = '';
  try {
    pintarConfiguracion(await api('/api/admin/saldo-inicial', { monto: Number($('saldo-inicial').value) }));
    $('ok-saldo').textContent = 'Saldo inicial guardado. Se aplica a las cuentas nuevas.';
  } catch (err) {
    mostrarError(err);
  }
});

async function iniciar() {
  try {
    pintarUsuarios(await api('/api/admin/usuarios'));
    pintarConfiguracion(await api('/api/admin/configuracion'));
    await pintarReportes();
  } catch (e) {
    mostrarError(e);
  }
}

iniciar();
