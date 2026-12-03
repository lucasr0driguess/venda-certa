const apiUrl = "/api/products";
const feedback = document.querySelector("#feedback");
const listElement = document.querySelector("#product-list");
const tableWrapper = document.querySelector("#product-table-wrapper");
const emptyState = document.querySelector("#product-empty");
const editor = document.querySelector("#product-editor");
const form = document.querySelector("#product-form");
const deleteDialog = document.querySelector("#delete-dialog");
let pendingDeleteId = null;

document.querySelectorAll("[data-section-link]").forEach((link) => {
    link.addEventListener("click", () => showSection(link.dataset.sectionLink));
});
window.addEventListener("hashchange", showHashSection);
document.querySelector("#new-product").addEventListener("click", () => openEditor());
document.querySelector("#close-editor").addEventListener("click", closeEditor);
document.querySelector("#cancel-editor").addEventListener("click", closeEditor);
document.querySelector("#clear-search").addEventListener("click", () => {
    document.querySelector("#search").value = "";
    loadProducts();
});
document.querySelector("#search-form").addEventListener("submit", (event) => {
    event.preventDefault();
    loadProducts(document.querySelector("#search").value);
});
form.addEventListener("submit", saveProduct);
deleteDialog.addEventListener("close", handleDeleteChoice);

showHashSection();
loadProducts();

function showHashSection() {
    const target = window.location.hash.slice(1) || "products";
    showSection(document.querySelector(`#${target}`) ? target : "products");
}

function showSection(sectionId) {
    document.querySelectorAll(".app-section").forEach((section) => {
        section.hidden = section.id !== sectionId;
    });
    document.querySelectorAll("[data-section-link]").forEach((link) => {
        link.classList.toggle("active", link.dataset.sectionLink === sectionId);
    });
}

async function loadProducts(search = "") {
    try {
        const query = search.trim() ? `?search=${encodeURIComponent(search.trim())}` : "";
        const products = await request(`${apiUrl}${query}`);
        renderProducts(products);
    } catch (error) {
        showFeedback(error.message, "error");
    }
}

function renderProducts(products) {
    listElement.replaceChildren();
    tableWrapper.hidden = products.length === 0;
    emptyState.hidden = products.length !== 0;

    products.forEach((product) => {
        const row = document.createElement("tr");
        row.append(
            cell(product.name),
            cell(product.barcode),
            cell(formatCurrency(product.price)),
            cell(product.stockQuantity),
            cell(product.minimumStock),
            actionCell(product)
        );
        listElement.append(row);
    });
}

function cell(value) {
    const element = document.createElement("td");
    element.textContent = value ?? "—";
    return element;
}

function actionCell(product) {
    const element = document.createElement("td");
    element.className = "actions";
    const edit = button("Editar", "button secondary small", () => editProduct(product.id));
    const remove = button("Excluir", "button ghost small", () => askDelete(product));
    element.append(edit, remove);
    return element;
}

function button(label, className, handler) {
    const element = document.createElement("button");
    element.type = "button";
    element.className = className;
    element.textContent = label;
    element.addEventListener("click", handler);
    return element;
}

function openEditor(product = null) {
    clearErrors();
    form.reset();
    document.querySelector("#product-id").value = product?.id ?? "";
    document.querySelector("#form-title").textContent = product ? "Alterar produto" : "Cadastrar produto";
    if (product) {
        document.querySelector("#name").value = product.name;
        document.querySelector("#barcode").value = product.barcode;
        document.querySelector("#description").value = product.description ?? "";
        document.querySelector("#price").value = product.price;
        document.querySelector("#minimumStock").value = product.minimumStock;
    } else {
        document.querySelector("#minimumStock").value = 0;
    }
    editor.hidden = false;
    document.querySelector("#name").focus();
}

function closeEditor() {
    editor.hidden = true;
    form.reset();
    clearErrors();
}

async function editProduct(id) {
    try {
        openEditor(await request(`${apiUrl}/${id}`));
    } catch (error) {
        showFeedback(error.message, "error");
    }
}

async function saveProduct(event) {
    event.preventDefault();
    clearErrors();
    const id = document.querySelector("#product-id").value;
    const payload = {
        name: document.querySelector("#name").value,
        barcode: document.querySelector("#barcode").value,
        description: document.querySelector("#description").value,
        price: document.querySelector("#price").value || null,
        minimumStock: toIntegerOrNull(document.querySelector("#minimumStock").value)
    };

    try {
        await request(id ? `${apiUrl}/${id}` : apiUrl, {
            method: id ? "PUT" : "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(payload)
        });
        closeEditor();
        showFeedback(id ? "Produto alterado com sucesso." : "Produto cadastrado com sucesso.", "success");
        await loadProducts(document.querySelector("#search").value);
    } catch (error) {
        showFieldErrors(error.fields);
        showFeedback(error.message, "error");
    }
}

function askDelete(product) {
    pendingDeleteId = product.id;
    document.querySelector("#delete-message").textContent =
        `O produto “${product.name}” será retirado do cadastro ativo.`;
    deleteDialog.showModal();
}

async function handleDeleteChoice() {
    const id = pendingDeleteId;
    pendingDeleteId = null;
    if (deleteDialog.returnValue !== "confirm" || id === null) {
        return;
    }
    try {
        await request(`${apiUrl}/${id}`, {method: "DELETE"});
        showFeedback("Produto excluído com sucesso.", "success");
        await loadProducts(document.querySelector("#search").value);
    } catch (error) {
        showFeedback(error.message, "error");
    }
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    if (response.ok) {
        return response.status === 204 ? null : response.json();
    }
    const error = await response.json().catch(() => ({message: "Não foi possível concluir a operação."}));
    const requestError = new Error(error.message || "Não foi possível concluir a operação.");
    requestError.fields = error.fields || {};
    throw requestError;
}

function showFeedback(message, type) {
    feedback.textContent = message;
    feedback.className = `feedback ${type}`;
    feedback.hidden = false;
}

function showFieldErrors(fields = {}) {
    Object.entries(fields).forEach(([field, message]) => {
        const target = document.querySelector(`[data-error-for="${field}"]`);
        if (target) target.textContent = message;
    });
}

function clearErrors() {
    document.querySelectorAll(".field-error").forEach((element) => {
        element.textContent = "";
    });
}

function formatCurrency(value) {
    return new Intl.NumberFormat("pt-BR", {style: "currency", currency: "BRL"}).format(value);
}

function toIntegerOrNull(value) {
    return value === "" ? null : Number(value);
}
