// 주문서: 장바구니 확인 (GET /carts), 주문 생성 (POST /orders)
// 서버가 장바구니 전체를 주문으로 만들고, 결제는 주문 상세 화면에서 한다

const form = document.querySelector('#order-form');
let cartItems = [];

async function loadCheckout() {
  try {
    const cart = await api('/carts?size=100');
    cartItems = cart.items.content;
    if (!cartItems.length) {
      showMessage('장바구니가 비어 있습니다.');
      return;
    }

    document.querySelector('#items').replaceChildren(...cartItems.map((item) => {
      const row = createRow(item.name, `${formatPrice(item.price)} · ${item.quantity}개`);
      row.append(element('div', 'price', formatPrice(item.price * item.quantity)));
      return row;
    }));
    const total = cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
    document.querySelector('#total').textContent = formatPrice(total);
    form.hidden = false;

    // 살 수 없는 상품이 섞여 있으면 주문이 실패하므로 미리 알려 준다
    const blocked = cartItems.filter((item) => item.status !== 'ON_SALE');
    if (blocked.length) {
      document.querySelector('#submit').disabled = true;
      showMessage(`지금 살 수 없는 상품이 있습니다: ${blocked.map((item) => item.name).join(', ')}`, 'error');
    }
  } catch (e) {
    showError(e);
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const button = document.querySelector('#submit');
  button.disabled = true; // 연달아 눌러 주문이 두 번 생기는 것을 막는다
  try {
    const order = await api('/orders', 'POST', {
      cartItemIds: cartItems.map((item) => item.cartItemId),
      shippingAddress: form.shippingAddress.value.trim()
    });
    // 뒤로 가기로 주문서에 돌아와 또 주문하지 않도록 주소를 바꿔치기한다
    location.replace(`/order.html?id=${order.orderId}`);
  } catch (e) {
    button.disabled = false;
    showError(e);
  }
});

loadCheckout();
