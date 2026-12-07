let availableProducts = [];
async function refreshOperations() {
    try {
        const [products, stock, sales] = await Promise.all([
            request("/api/products"), request("/api/inventory"), request("/api/sales")
        ]);
        availableProducts = products;
        fillProductSelect(document.querySelector("#entry-product"));
        renderStock(stock);
        renderSales(sales);
    } catch (error) { showFeedback(error.message, "error"); }
}
function fillProductSelect(select) {
    const previous = select.value;
    select.replaceChildren(new Option("Selecione um produto", ""));
    availableProducts.forEach(p => select.add(new Option(p.name, p.id)));
    select.value = previous;
}
function renderStock(stock) {
    const container = document.querySelector("#inventory-list");
    container.replaceChildren();
    if (!stock.length) { container.textContent = "Não existem produtos para apresentar."; return; }
    const table = document.createElement("table");
    const header = document.createElement("tr");
    ["Produto", "Disponível", "Mínimo", "Situação"].forEach(label => {
        const th = document.createElement("th"); th.textContent = label; header.append(th);
    });
    table.append(header);
    stock.forEach(p => {
        const row = document.createElement("tr");
        row.append(cell(p.name), cell(p.quantity), cell(p.minimumStock),
            cell(p.lowStock ? "Estoque baixo" : "Estoque suficiente"));
        table.append(row);
    });
    container.append(table);
}
function addSaleRow() {
    const row = document.createElement("div");
    row.className = "field-row";
    const select = document.createElement("select"); select.required = true; fillProductSelect(select);
    const quantity = document.createElement("input");
    quantity.type = "number"; quantity.min = "1"; quantity.step = "1"; quantity.required = true;
    quantity.placeholder = "Quantidade"; quantity.setAttribute("aria-label", "Quantidade");
    select.setAttribute("aria-label", "Produto");
    row.append(select, quantity, button("Remover", "button ghost", () => row.remove()));
    document.querySelector("#sale-items").append(row);
}
function renderSales(sales) {
    const container = document.querySelector("#sales-list"); container.replaceChildren();
    if (!sales.length) { container.textContent = "Não existem vendas registradas."; return; }
    sales.forEach(sale => {
        const row = document.createElement("p");
        row.append(document.createTextNode(
            "#" + sale.id + " — " + new Date(sale.date).toLocaleString("pt-BR") + " — " + formatCurrency(sale.total) + " "
        ), button("Detalhes", "button secondary", async () => {
            try { displaySale(await request("/api/sales/" + sale.id)); }
            catch (error) { showFeedback(error.message, "error"); }
        }));
        container.append(row);
    });
}
function displaySale(sale) {
    const detail = document.querySelector("#sale-detail"); detail.hidden = false; detail.replaceChildren();
    const title = document.createElement("h2"); title.textContent = "Venda #" + sale.id;
    const date = document.createElement("p"); date.textContent = new Date(sale.date).toLocaleString("pt-BR");
    detail.append(title, date);
    sale.items.forEach(item => {
        const line = document.createElement("p");
        line.textContent = item.name + " — " + item.quantity + " × " + formatCurrency(item.unitPrice) +
            " = " + formatCurrency(item.subtotal);
        detail.append(line);
    });
    const total = document.createElement("strong"); total.textContent = "Total: " + formatCurrency(sale.total);
    detail.append(total);
}
async function submitOperation(url, payload) {
    return request(url, {method: "POST", headers: {"Content-Type": "application/json"}, body: JSON.stringify(payload)});
}
document.querySelector("#entry-form").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        await submitOperation("/api/inventory/entries", {
            productId: document.querySelector("#entry-product").value,
            quantity: document.querySelector("#entry-quantity").value
        });
        document.querySelector("#entry-quantity").value = "";
        showFeedback("Entrada registrada com sucesso.", "success");
        await refreshOperations(); await loadProducts();
    } catch (error) { showFeedback(error.message + " " + Object.values(error.fields || {}).join(" "), "error"); }
});
document.querySelector("#sale-form").addEventListener("submit", async event => {
    event.preventDefault();
    const items = [...document.querySelector("#sale-items").children].map(row => ({
        productId: row.querySelector("select").value, quantity: row.querySelector("input").value
    }));
    try {
        const sale = await submitOperation("/api/sales", {items});
        document.querySelector("#sale-items").replaceChildren();
        showFeedback("Venda registrada. Total: " + formatCurrency(sale.total), "success");
        displaySale(sale); await refreshOperations(); await loadProducts();
    } catch (error) { showFeedback(error.message + " " + Object.values(error.fields || {}).join(" "), "error"); }
});
document.querySelector("#add-sale-item").addEventListener("click", addSaleRow);
document.querySelector("#refresh-inventory").addEventListener("click", refreshOperations);
document.querySelector("#refresh-sales").addEventListener("click", refreshOperations);
window.addEventListener("hashchange", refreshOperations);
refreshOperations();
