// 주문 관리 (GET /admin/orders), 주문 상태 변경 (PATCH /admin/orders/{id}/status)

const filter = document.querySelector('#filter');
let currentPage = 1;

async function loadOrders(pageNumber) {
  currentPage = pageNumber;
  try {
    const page = await api(`/admin/orders?${toQuery(filter, pageNumber)}`);
    document.querySelector('#orders').replaceChildren(...page.content.map((order) => {
      const row = createRow(formatOrderNumber(order), `${order.userEmail || '탈퇴한 회원'} · ${formatPrice(order.totalAmount)}`);
      row.append(element('span', 'badge', ORDER_STATUS_NAMES[order.status] || order.status));
      // 결제 완료와 환불은 실제 돈이 움직여야 하므로 여기서 상태만 바꾸지 않는다
      if (order.status === 'PENDING') {
        row.append(createButton('주문 취소', 'red', () => cancelOrder(order)));
      }
      return row;
    }));
    // 이 API만 페이지 번호가 page(0부터)로 오므로 다른 화면과 같게 맞춘다
    renderPagination({ ...page, currentPage: page.page + 1 }, loadOrders);
    showMessage(page.content.length ? '' : '주문이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

async function cancelOrder(order) {
  if (!confirm(`${formatOrderNumber(order)} 주문을 취소할까요?`)) return;
  try {
    await api(`/admin/orders/${order.orderId}/status`, 'PATCH', { status: 'CANCELLED' });
    await loadOrders(currentPage);
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadOrders);
loadOrders(1);
