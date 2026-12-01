// src/main/resources/static/app.js
const USUARIO_ID = 1;
const API_URL = "/api";

let productos = [];
let seleccionado = null;
const ordenesAbiertas = new Set();

const elLinea = document.getElementById("lineaCredito");
const elCatalogo = document.getElementById("catalogo");
const elNombreSel = document.getElementById("productoSeleccionadoNombre");
const elInicialRange = document.getElementById("inicialRange");
const elInicialPct = document.getElementById("inicialPctLabel");
const elCuotasSelect = document.getElementById("cuotasSelect");
const elSimTotal = document.getElementById("simTotal");
const elSimInicial = document.getElementById("simInicial");
const elSimCuota = document.getElementById("simCuota");
const elBtnConfirmar = document.getElementById("btnConfirmarOrden");
const elMensaje = document.getElementById("mensajeEstado");
const elListaOrdenes = document.getElementById("listaOrdenes");

function money(val) {
  return `$${Number(val || 0).toFixed(2)}`;
}

function actualizarSimulador() {
  const pct = Number(elInicialRange.value);
  const cuotas = Number(elCuotasSelect.value);
  elInicialPct.textContent = `${pct}%`;

  if (!seleccionado) {
    elSimTotal.textContent = "$0.00";
    elSimInicial.textContent = "$0.00";
    elSimCuota.textContent = "$0.00";
    elBtnConfirmar.disabled = true;
    return;
  }

  const total = Number(seleccionado.precio);
  const inicial = total * (pct / 100);
  const cuota = (total - inicial) / cuotas;

  elSimTotal.textContent = money(total);
  elSimInicial.textContent = money(inicial);
  elSimCuota.textContent = money(cuota);
  elBtnConfirmar.disabled = false;
}

function renderCatalogo() {
  elCatalogo.innerHTML = "";
  productos.forEach((p) => {
    const card = document.createElement("div");
    card.className = `card ${seleccionado && seleccionado.id === p.id ? "selected" : ""}`;
    card.innerHTML = `
      <img src="${p.imagenUrl || ""}" alt="${p.nombre}" />
      <div class="card-body">
        <span class="tag">${p.categoria} · Hasta ${p.maxCuotas} cuotas</span>
        <h3 class="card-title">${p.nombre}</h3>
        <div class="price">${money(p.precio)}</div>
      </div>
    `;
    card.addEventListener("click", () => {
      seleccionado = p;
      elNombreSel.textContent = `Seleccionado: ${p.nombre}`;
      renderCatalogo();
      actualizarSimulador();
    });
    elCatalogo.appendChild(card);
  });
}

function renderOrdenes(ordenes) {
  elListaOrdenes.innerHTML = "";
  if (!ordenes.length) {
    elListaOrdenes.innerHTML = `<p class="muted">Aún no tienes órdenes registradas.</p>`;
    return;
  }

  ordenes.forEach((o) => {
    const div = document.createElement("div");
    div.className = `orden-card ${ordenesAbiertas.has(o.id) ? "abierta" : ""}`;
    const esCompletada = o.estado === "COMPLETADA";

    const cuotasHtml = (o.cuotas || []).map((c) => {
      const pagada = c.estado === "PAGADA";
      return `
        <div class="cuota-item">
          <div><strong>Cuota #${c.numeroCuota}</strong> — ${money(c.monto)}</div>
          <div class="muted">Vence: ${c.fechaVencimiento}</div>
          <div class="muted">Estado: <strong>${c.estado}</strong></div>
          ${!pagada
            ? `<button class="btn-pagar" onclick="pagarCuota(${c.id})">Pagar cuota</button>`
            : `<div class="accent" style="margin-top:0.4rem;font-size:0.85rem;">Pagada (${c.fechaPago || ""})</div>`
          }
        </div>
      `;
    }).join("");

    div.innerHTML = `
      <div class="orden-header">
        <div>
          <strong>Orden #${o.id} · ${o.producto?.nombre || "Producto"}</strong>
          <div class="muted">Total: ${money(o.montoTotal)} | Inicial: ${money(o.montoInicial)}</div>
        </div>
        <span class="badge ${esCompletada ? "completada" : ""}">${o.estado}</span>
      </div>
      <div class="cuotas-grid">${cuotasHtml}</div>
    `;

    div.addEventListener("click", (e) => {
      if (e.target.closest(".btn-pagar")) return;

      const estaAbierta = div.classList.toggle("abierta");
      if (estaAbierta) {
        ordenesAbiertas.add(o.id);
      } else {
        ordenesAbiertas.delete(o.id);
      }
    });

    elListaOrdenes.appendChild(div);
  });
}

async function cargarTodo() {
  const [resUser, resProd, resOrd] = await Promise.all([
    fetch(`${API_URL}/usuarios/${USUARIO_ID}`),
    fetch(`${API_URL}/productos`),
    fetch(`${API_URL}/ordenes/usuario/${USUARIO_ID}`)
  ]);

  const user = await resUser.json();
  productos = await resProd.json();
  const ordenes = await resOrd.json();

  elLinea.textContent = money(user.lineaCredito);
  renderCatalogo();
  renderOrdenes(ordenes);
  actualizarSimulador();
}

elBtnConfirmar.addEventListener("click", async () => {
  if (!seleccionado) return;
  elMensaje.textContent = "Procesando orden...";

  const payload = {
    usuarioId: USUARIO_ID,
    productoId: seleccionado.id,
    porcentajeInicial: Number(elInicialRange.value) / 100,
    cantidadCuotas: Number(elCuotasSelect.value)
  };

  const res = await fetch(`${API_URL}/ordenes`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  const data = await res.json();
  if (!res.ok) {
    elMensaje.style.color = "#dc2626";
    elMensaje.textContent = data.error || "No se pudo crear la orden";
    return;
  }

  elMensaje.style.color = "#059669";
  elMensaje.textContent = `Orden #${data.id} creada con éxito.`;
  await cargarTodo();
});

window.pagarCuota = async function (cuotaId) {
  await fetch(`${API_URL}/cuotas/${cuotaId}/pagar`, { method: "POST" });
  await cargarTodo();
};

elInicialRange.addEventListener("input", actualizarSimulador);
elCuotasSelect.addEventListener("change", actualizarSimulador);

cargarTodo();