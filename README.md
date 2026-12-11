# Mars Spins

Proyecto Integrador de Estructura de Datos (UTEZ): un casino con dinero ficticio hecho en Java con Spring Boot. Tiene ruleta, blackjack, tragamonedas y dados.

## Cómo correrlo

1. Abre la carpeta del proyecto en IntelliJ (la que tiene `pom.xml`).
2. Ejecuta `MarsSpinsApplication`.
3. Entra a **http://localhost:8080** y crea una cuenta.

Las cuentas se guardan en memoria: al apagar el servidor se borran.

Cuenta de administrador: usuario `admin`, contraseña `admin1234`.

## Funcionalidades

- Registro e inicio de sesión (con usuario o correo); la contraseña se guarda cifrada.
- Saldo ficticio inicial y fichas gratis cada 2 minutos si te quedas sin saldo.
- Ruleta, blackjack, tragamonedas y dados, con sus reglas antes de jugar.
- Historial de partidas, estadísticas (jugadas, victorias, derrotas y balance) y ranking.
- Juego responsable: aviso de dinero ficticio, reloj de sesión con aviso cada 30 minutos e información sobre la ludopatía.
- Administrador: suspender y eliminar cuentas, cambiar el saldo inicial, activar o desactivar juegos y ver reportes de uso.

## Estructuras y algoritmos

| Qué | Archivo | Para qué se usa |
|---|---|---|
| Arreglo | `servicio/RuletaService.java`, `TragamonedasService.java`, `DadosService.java` | Las 37 casillas de la ruleta, los símbolos y premios del tragamonedas y cuántas veces salió cada suma en los dados |
| Pila | `modelo/Pila.java` | El mazo del blackjack |
| Lista simple | `modelo/ListaSimple.java` | Últimos 10 resultados de la ruleta, las manos del blackjack y el historial de partidas |
| Ordenamiento por inserción | `algoritmos/Ordenamiento.java` | Ordena los números apostados en la ruleta y las cuentas del ranking |
| Búsqueda binaria | `algoritmos/Busqueda.java` | Busca el número ganador entre los apostados |
| TAD | `modelo/TAD_CuentaUsuario.java` | La cuenta del jugador y su saldo (se usa en los 4 juegos) |

## Carpetas

```
src/main/java/mx/edu/utez/
├── modelo/       Nodo, Pila, ListaSimple, TAD_CuentaUsuario, PartidaBlackjack
├── algoritmos/   Ordenamiento, Busqueda
├── servicio/     La lógica de cada juego y de las cuentas
├── controlador/  Reciben las peticiones de la página (/api/...)
└── dto/          Lo que se manda y se recibe como JSON
src/main/resources/static/   Las páginas (HTML, CSS y JS)
```
