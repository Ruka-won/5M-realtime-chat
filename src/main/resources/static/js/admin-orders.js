// 주문 관리 (GET /admin/orders), 주문 상태 변경 (PATCH /admin/orders/{id}/status)

const filter = document.querySelector('#filter');
// 한 단계씩만 바꿀 수 있다: 결제 완료 → 상품 준비 중 → 배송 중 → 배송 완료
const NEXT_STATUS = { PAID: 'PREPARING', PREPARING: 'SHIPPING', SHIPPING: 'DELIVERED' };
let currentPage = 1;

async function loadOrders(pageNumber) {
  currentPage = pageNumber;
  try {
    const page = await api(`/admin/orders?${toQuery(filter, pageNumber)}`);
    document.querySelector('#orders').replaceChildren(...page.content.map((order) => {
      const row = createRow(formatOrderNumber(order), `${order.userEmail} · ${formatPrice(order.totalAmount)}`);
      row.append(element('span', 'badge', ORDER_STATUS_NAMES[order.status] || order.status));
      const next = NEXT_STATUS[order.status];
      if (next) {
        row.append(createButton(`${ORDER_STATUS_NAMES[next]}(으)로 변경`, 'yellow', () => changeStatus(order, next)));
      }
      return row;
    }));
    renderPagination(page, loadOrders);
    showMessage(page.content.length ? '' : '주문이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

async function changeStatus(order, status) {
  try {
    await api(`/admin/orders/${order.orderId}/status`, 'PATCH', { status });
    await loadOrders(currentPage);
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadOrders);
loadOrders(1);
