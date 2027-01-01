// 주문 내역 (GET /orders)

const filter = document.querySelector('#filter');

async function loadOrders(pageNumber) {
  try {
    const page = await api(`/orders?${toQuery(filter, pageNumber)}`);
    const orders = page.content;

    document.querySelector('#orders').replaceChildren(...orders.map((order) => {
      const title = order.productSummary || formatOrderNumber(order);
      const sub = [order.productSummary && formatOrderNumber(order), formatDate(order.createdAt)];
      const row = createRow(title, sub.filter(Boolean).join(' · '), `/order.html?id=${order.orderId}`);
      row.append(
        element('span', 'badge', ORDER_STATUS_NAMES[order.status] || order.status)
      );
      return row;
    }));
    renderPagination(page, loadOrders);
    showMessage(orders.length ? '' : '주문 내역이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadOrders);
loadOrders(1);
