// 주문 내역 (GET /orders), 문의하기 (POST /chat-rooms)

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
        element('span', 'badge', ORDER_STATUS_NAMES[order.status] || order.status),
        createButton('문의', 'yellow', () => openInquiry(order))
      );
      return row;
    }));
    renderPagination(page, loadOrders);

    // 서버가 아직 검색 조건을 지원하지 않으면 전체가 오므로 그 사실을 알려 준다
    const status = filter.status.value;
    const ignored = orders.some((order) => (status && order.status !== status)
      || (filter.keyword.value.trim() && order.productSummary === undefined));
    if (ignored) showMessage('주문 검색은 아직 준비 중이라 전체 주문을 보여 줍니다.');
    else showMessage(orders.length ? '' : '주문 내역이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadOrders);
loadOrders(1);
