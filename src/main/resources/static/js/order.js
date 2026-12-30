// 주문 상세 (GET /orders/{id}), 결제 확인 (POST /payments/confirm),
// 주문 취소 (POST /orders/{id}/cancel), 환불 (POST /orders/{id}/refunds), 문의하기 (POST /chat-rooms)

const params = new URLSearchParams(location.search);
const orderId = Number(params.get('id'));
const payForm = document.querySelector('#pay-form');
const refundForm = document.querySelector('#refund-form');
const cancelButton = document.querySelector('#cancel');
const payButton = document.querySelector('#pay');
// 결제창에서 돈은 냈는데 서버 확인이 실패했을 때, 다시 결제하지 않고 확인만 하려고 저장해 둔다
const PAID_KEY = `paid-order-${orderId}`;
let order;

/** 주문 상세(order), 결제 완료(done), 환불(refund-form) 중 하나만 보여 준다. */
function showView(id, title) {
  ['order', 'done', 'refund-form'].forEach((view) => {
    document.querySelector(`#${view}`).hidden = view !== id;
  });
  document.querySelector('#title').textContent = title;
}

async function loadOrder() {
  order = await api(`/orders/${orderId}`);

  document.querySelector('#order-number').textContent = formatOrderNumber(order);
  document.querySelector('#status').replaceChildren(
    element('span', 'badge', ORDER_STATUS_NAMES[order.status] || order.status));
  document.querySelector('#created-at').textContent = formatDate(order.createdAt);
  document.querySelector('#address').textContent = `배송지: ${order.shippingAddress}`;
  document.querySelector('#total').textContent = formatPrice(order.totalAmount);
  document.querySelector('#items').replaceChildren(...order.items.map((item) => {
    const row = createRow(item.productName, `${formatPrice(item.unitPrice)} · ${item.quantity}개`,
      item.productId ? `/product.html?id=${item.productId}` : '');
    row.append(element('div', 'price', formatPrice(item.unitPrice * item.quantity)));
    return row;
  }));

  // 주문 상태에 맞는 버튼만 보여 준다
  const isPending = order.status === 'PENDING';
  if (!isPending) localStorage.removeItem(PAID_KEY);
  const isPaid = Boolean(localStorage.getItem(PAID_KEY));
  payForm.hidden = !isPending;
  payForm.querySelectorAll('label').forEach((label) => {
    label.hidden = isPaid;
    label.querySelector('input').disabled = isPaid;
  });
  payButton.textContent = isPaid ? '결제 확인 다시 하기' : '결제하기';
  cancelButton.hidden = !isPending || isPaid;
  document.querySelector('#open-refund').hidden = order.status !== 'PAID';
  showView('order', '주문 상세');
}

// ==== 결제 ====
// 결제창에서 결제 → 서버에 결제 ID 전달 → 서버가 포트원에 실제 금액을 조회해서 확정

async function openPaymentWindow() {
  if (!PORTONE.storeId || !PORTONE.channelKey) {
    throw new Error('결제 설정(상점 ID, 채널 키)이 아직 등록되지 않았습니다.');
  }
  if (!window.PortOne) {
    throw new Error('결제창을 불러오지 못했습니다. 새로고침한 뒤 다시 시도해 주세요.');
  }
  const first = order.items[0].productName;
  const others = order.items.length - 1;
  const result = await PortOne.requestPayment({
    storeId: PORTONE.storeId,
    channelKey: PORTONE.channelKey,
    // 결제를 시도할 때마다 새로운 ID가 필요하다
    paymentId: `order-${orderId}-${Date.now()}`,
    orderName: others ? `${first} 외 ${others}건` : first,
    totalAmount: order.totalAmount,
    currency: 'KRW',
    payMethod: 'CARD',
    customer: {
      fullName: payForm.fullName.value.trim(),
      phoneNumber: payForm.phoneNumber.value.replaceAll('-', ''),
      email: payForm.email.value.trim()
    },
    // 휴대폰에서는 결제창으로 이동했다가 이 주소로 돌아온다
    redirectUrl: `${location.origin}/order.html?id=${orderId}`
  });
  if (!result) throw new Error('결제 결과를 받지 못했습니다. 주문 내역을 확인해 주세요.');
  if (result.code) throw new Error(result.message || '결제가 취소되었습니다.');
  localStorage.setItem(PAID_KEY, result.paymentId);
}

async function confirmPayment() {
  showMessage('결제를 확인하는 중입니다.');
  try {
    await api('/payments/confirm', 'POST', {
      orderId,
      paymentId: localStorage.getItem(PAID_KEY),
      amount: order.totalAmount
    });
  } catch (e) {
    // 웹훅이 먼저 처리했을 수 있으므로 주문 상태를 다시 본다
    await loadOrder();
    if (order.status === 'PENDING') {
      e.message = `결제 확인에 실패했습니다. 다시 결제하지 말고 '결제 확인 다시 하기'를 눌러 주세요.\n(${e.message})`;
      throw e;
    }
  }
  await loadOrder();
  if (order.status === 'PAID') {
    document.querySelector('#done-number').textContent = formatOrderNumber(order);
    document.querySelector('#done-amount').textContent = formatPrice(order.totalAmount);
    showView('done', '결제 완료');
    showMessage('결제가 완료되었습니다.', 'success');
  } else showMessage(`현재 주문 상태: ${ORDER_STATUS_NAMES[order.status]}`);
}

payForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  payButton.disabled = true;
  try {
    if (!localStorage.getItem(PAID_KEY)) await openPaymentWindow();
    await confirmPayment();
  } catch (e) {
    showError(e);
  }
  payButton.disabled = false;
});

// ==== 취소, 환불, 문의 ====

cancelButton.addEventListener('click', async () => {
  if (!confirm('이 주문을 취소할까요?')) return;
  cancelButton.disabled = true;
  try {
    await api(`/orders/${orderId}/cancel`, 'POST');
    await loadOrder();
    showMessage('주문이 취소되었습니다.', 'success');
  } catch (e) {
    showError(e);
  }
  cancelButton.disabled = false;
});

document.querySelector('#open-refund').addEventListener('click', () => {
  showMessage('');
  showView('refund-form', '환불 요청');
});

document.querySelector('#close-refund').addEventListener('click', () => {
  showMessage('');
  showView('order', '주문 상세');
});

refundForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (!confirm(`${formatPrice(order.totalAmount)}을 환불할까요?`)) return;
  const button = document.querySelector('#refund');
  button.disabled = true;
  try {
    await api(`/orders/${orderId}/refunds`, 'POST', { reason: refundForm.reason.value.trim() });
    await loadOrder();
    showMessage('환불되었습니다.', 'success');
  } catch (e) {
    showError(e);
  }
  button.disabled = false;
});

document.querySelector('#inquiry').addEventListener('click', () => openInquiry(order));

// ==== 시작 ====

async function start() {
  try {
    // 휴대폰 결제창에서 돌아왔을 때: 주소에 결제 결과가 붙어 있다
    const paymentId = params.get('paymentId');
    const failMessage = params.get('code') && (params.get('message') || '결제가 취소되었습니다.');
    if (paymentId) {
      if (!failMessage) localStorage.setItem(PAID_KEY, paymentId);
      history.replaceState(null, '', `/order.html?id=${orderId}`); // 새로고침해도 다시 처리하지 않게 한다
    }

    await loadOrder();
    if (failMessage) showMessage(failMessage, 'error');
    if (order.status === 'PENDING' && localStorage.getItem(PAID_KEY)) await confirmPayment();
  } catch (e) {
    showError(e);
    return;
  }

  // 내 정보를 불러올 수 있으면 주문자 칸을 미리 채운다
  try {
    const me = await api('/users/me');
    payForm.fullName.value = me.name;
    payForm.phoneNumber.value = me.phone;
    payForm.email.value = me.email;
  } catch (e) {
    // 못 불러와도 직접 입력하면 되므로 넘어간다
  }
}

start();
