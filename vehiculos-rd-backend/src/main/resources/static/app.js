const API = "/api";

let token = localStorage.getItem("vehiculosToken");
let currentUser = JSON.parse(localStorage.getItem("vehiculosUser") || "null");
let myVehicles = [];

const $ = (id) => document.getElementById(id);

function showMessage(id, message, type = "") {
    const element = $(id);
    element.textContent = message;
    element.className = `message ${type}`;
}

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

function money(value) {
    return new Intl.NumberFormat("es-DO", {
        style: "currency",
        currency: "DOP",
        maximumFractionDigits: 0
    }).format(value);
}

async function apiRequest(path, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(API + path, {
        ...options,
        headers
    });

    const text = await response.text();
    let data = null;

    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = text;
        }
    }

    if (!response.ok) {
        let message = typeof data === "string"
            ? data
            : data?.message || data?.detail || data?.error;

        if (!message && data?.errors) {
            message = JSON.stringify(data.errors);
        }

        throw new Error(message || `Error HTTP ${response.status}`);
    }

    return data;
}

// ---------------- AUTENTICACIÓN ----------------

function showAuth(mode) {
    $("authSection").classList.remove("hidden");
    $("authTitle").textContent =
        mode === "registro" ? "Crear una cuenta" : "Iniciar sesión";

    $("nombreGroup").classList.toggle("hidden", mode !== "registro");
    $("telefonoGroup").classList.toggle("hidden", mode !== "registro");

    $("nombre").required = mode === "registro";
    $("password").minLength = mode === "registro" ? 8 : 1;

    $("authForm").dataset.mode = mode;
    $("authForm").reset();

    showMessage("authMessage", "");
    $("authSection").scrollIntoView({ behavior: "smooth" });
}

function saveSession(data) {
    if (!data || !data.token) {
        throw new Error("El servidor no devolvió un token de autenticación.");
    }

    token = data.token;
    currentUser = data.usuario;

    localStorage.setItem("vehiculosToken", token);
    localStorage.setItem("vehiculosUser", JSON.stringify(currentUser));

    updateSessionUI();
}

function updateSessionUI() {
    const loggedIn = Boolean(token);

    $("btnLogin").classList.toggle("hidden", loggedIn);
    $("btnRegistro").classList.toggle("hidden", loggedIn);
    $("btnLogout").classList.toggle("hidden", !loggedIn);

    $("userSection").classList.toggle("hidden", !loggedIn);
    $("btnPublish").classList.toggle("hidden", !loggedIn);
    $("myVehicles").classList.toggle("hidden", !loggedIn);

    if (loggedIn) {
        $("welcomeMessage").textContent =
            `Bienvenido${currentUser?.nombre ? ", " + currentUser.nombre : ""}`;
    } else {
        $("authSection").classList.add("hidden");
        $("vehicleSection").classList.add("hidden");
        myVehicles = [];
        renderMyVehicles();
    }
}

$("btnLogin").addEventListener("click", () => showAuth("login"));
$("btnRegistro").addEventListener("click", () => showAuth("registro"));

$("btnCancelAuth").addEventListener("click", () => {
    $("authSection").classList.add("hidden");
});

$("btnLogout").addEventListener("click", () => {
    token = null;
    currentUser = null;
    localStorage.removeItem("vehiculosToken");
    localStorage.removeItem("vehiculosUser");
    updateSessionUI();
    showMessage("catalogMessage", "Has cerrado sesión correctamente.", "success");
});

$("authForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const mode = event.currentTarget.dataset.mode;

    const credentials = {
        email: $("email").value.trim(),
        password: $("password").value
    };

    if (mode === "registro") {
        credentials.nombre = $("nombre").value.trim();
        credentials.telefono = $("telefono").value.trim() || null;
    }

    const endpoint = mode === "registro" ? "/auth/registro" : "/auth/login";

    try {
        const data = await apiRequest(endpoint, {
            method: "POST",
            body: JSON.stringify(credentials)
        });

        saveSession(data);
        await loadMyVehicles();

        $("authSection").classList.add("hidden");
        $("authForm").reset();

        showMessage(
            "catalogMessage",
            mode === "registro"
                ? "Cuenta creada correctamente. ¡Bienvenido!"
                : "Inicio de sesión exitoso.",
            "success"
        );
    } catch (error) {
        showMessage("authMessage", error.message, "error");
    }
});

// ---------------- CATÁLOGO ----------------

function vehicleCard(vehicle) {
    return `
        <article class="vehicle-card">
            <span class="status">Disponible</span>
            <h3>${escapeHTML(vehicle.marca)} ${escapeHTML(vehicle.modelo)}</h3>
            <p class="price">${money(vehicle.precio)}</p>
            <p>
                Año: ${escapeHTML(vehicle.anio)}<br>
                Kilometraje: ${escapeHTML(vehicle.kilometraje)} km<br>
                Provincia: ${escapeHTML(vehicle.provincia)}<br>
                Condición: ${escapeHTML(vehicle.condicion)}<br>
                Transmisión: ${escapeHTML(vehicle.transmision || "No especificada")}<br>
                Combustible: ${escapeHTML(vehicle.combustible || "No especificado")}
            </p>
            <p>${escapeHTML(vehicle.descripcion || "Sin descripción.")}</p>
            <p>Publicado por: ${escapeHTML(vehicle.propietario?.nombre || "Usuario")}</p>
        </article>
    `;
}

async function loadCatalog() {
    try {
        const data = await apiRequest("/vehiculos");
        const vehicles = data.content || [];

        $("vehicleList").innerHTML = vehicles.length
            ? vehicles.map(vehicleCard).join("")
            : "<p>No hay vehículos disponibles en este momento.</p>";

        showMessage(
            "catalogMessage",
            `Se encontraron ${data.totalElements ?? vehicles.length} vehículos.`
        );
    } catch (error) {
        $("vehicleList").innerHTML = "";
        showMessage("catalogMessage", error.message, "error");
    }
}

// ---------------- CREAR Y EDITAR VEHÍCULOS ----------------

function showVehicleForm(vehicle = null) {
    if (!token) {
        showAuth("login");
        showMessage("authMessage", "Inicia sesión para publicar un vehículo.");
        return;
    }

    $("vehicleSection").classList.remove("hidden");
    $("vehicleFormTitle").textContent =
        vehicle ? "Editar vehículo" : "Publicar vehículo";

    $("vehicleForm").reset();
    $("vehicleId").value = vehicle?.id || "";

    if (vehicle) {
        $("marca").value = vehicle.marca;
        $("modelo").value = vehicle.modelo;
        $("anio").value = vehicle.anio;
        $("kilometraje").value = vehicle.kilometraje;
        $("precio").value = vehicle.precio;
        $("provincia").value = vehicle.provincia;
        $("condicion").value = vehicle.condicion;
        $("transmision").value = vehicle.transmision || "";
        $("combustible").value = vehicle.combustible || "";
        $("descripcion").value = vehicle.descripcion || "";
    }

    showMessage("vehicleMessage", "");
    $("vehicleSection").scrollIntoView({ behavior: "smooth" });
}

$("btnPublish").addEventListener("click", () => showVehicleForm());

$("btnCancelVehicle").addEventListener("click", () => {
    $("vehicleSection").classList.add("hidden");
    $("vehicleForm").reset();
});

function vehiclePayload() {
    return {
        marca: $("marca").value.trim(),
        modelo: $("modelo").value.trim(),
        anio: Number($("anio").value),
        kilometraje: Number($("kilometraje").value),
        precio: Number($("precio").value),
        provincia: $("provincia").value,
        condicion: $("condicion").value,
        transmision: $("transmision").value || null,
        combustible: $("combustible").value || null,
        descripcion: $("descripcion").value.trim() || null
    };
}

$("vehicleForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = $("vehicleId").value;
    const payload = vehiclePayload();

    try {
        if (id) {
            const updated = await apiRequest(`/vehiculos/${id}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });

            myVehicles = myVehicles.map(v => v.id === id ? updated : v);
            showMessage("vehicleMessage", "Vehículo actualizado correctamente.", "success");
        } else {
            const created = await apiRequest("/vehiculos", {
                method: "POST",
                body: JSON.stringify(payload)
            });

            myVehicles.unshift(created);

            showMessage(
                "vehicleMessage",
                "Vehículo registrado. Quedó pendiente de revisión.",
                "success"
            );
        }

        renderMyVehicles();
        $("vehicleForm").reset();
        $("vehicleId").value = "";

        setTimeout(() => {
            $("vehicleSection").classList.add("hidden");
        }, 1200);

    } catch (error) {
        showMessage("vehicleMessage", error.message, "error");
    }
});

// ---------------- MIS PUBLICACIONES ----------------

// ---------------- MIS PUBLICACIONES ----------------

async function loadMyVehicles() {
    if (!token) {
        myVehicles = [];
        renderMyVehicles();
        return;
    }

    try {
        const data = await apiRequest("/vehiculos/mios");
        myVehicles = data.content || [];
        renderMyVehicles();
    } catch (error) {
        showMessage("catalogMessage", error.message, "error");
        throw error;
    }
}
function myVehicleCard(vehicle) {
    return `
        <article class="vehicle-card">
            <span class="status">${escapeHTML(vehicle.estado)}</span>
            <h3>${escapeHTML(vehicle.marca)} ${escapeHTML(vehicle.modelo)}</h3>
            <p class="price">${money(vehicle.precio)}</p>
            <p>
                Año: ${escapeHTML(vehicle.anio)}<br>
                Provincia: ${escapeHTML(vehicle.provincia)}<br>
                Condición: ${escapeHTML(vehicle.condicion)}
            </p>
            <div class="card-actions">
                <button class="btn btn-outline" data-action="edit" data-id="${escapeHTML(vehicle.id)}">
                    Editar
                </button>
                <button class="btn btn-danger" data-action="delete" data-id="${escapeHTML(vehicle.id)}">
                    Eliminar
                </button>
            </div>
        </article>
    `;
}

function renderMyVehicles() {
    $("myVehicleList").innerHTML = myVehicles.length
        ? myVehicles.map(myVehicleCard).join("")
        : "<p>Aún no has publicado vehículos en esta sesión.</p>";
}

$("myVehicleList").addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;

    const id = button.dataset.id;
    const action = button.dataset.action;
    const vehicle = myVehicles.find(v => v.id === id);

    if (!vehicle) return;

    if (action === "edit") {
        showVehicleForm(vehicle);
    }

    if (action === "delete") {
        if (!confirm(`¿Seguro que deseas eliminar ${vehicle.marca} ${vehicle.modelo}?`)) {
            return;
        }

        try {
            await apiRequest(`/vehiculos/${id}`, {
                method: "DELETE"
            });

await loadMyVehicles();

            showMessage("catalogMessage", "Vehículo eliminado correctamente.", "success");
            loadCatalog();
        } catch (error) {
            showMessage("catalogMessage", error.message, "error");
        }
    }
});

// ---------------- INICIO ----------------

updateSessionUI();
renderMyVehicles();
loadCatalog();

if (token) {
    loadMyVehicles();
}
