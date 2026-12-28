// 장바구니 조회 (GET /carts)

async function loadCart() {
  try {
    // 서버가 허용하는 최대 개수(100개)까지 한 번에 가져온다
    const cart = await api('/carts?size=100');
    const items = cart.items.content;

    document.querySelector('#items').replaceChildren(...items.map((item) => {
      const row = element('div', 'row');
      const main = element('div', 'row-main');
      const name = element('a', 'card-name', item.name);
      name.href = `/product.html?id=${item.productId}`;
      main.append(name, element('div', 'row-sub', `${formatPrice(item.price)} · ${item.quantity}개 · ${STATUS_NAMES[item.status]}`));
      row.append(main, element('div', 'price', formatPrice(item.price * item.quantity)));
      return row;
    }));

    const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
    document.querySelector('#total').textContent = formatPrice(total);
    document.querySelector('#cart').hidden = false;
    showMessage(items.length ? '' : '장바구니가 비어 있습니다.');
  } catch (e) {
    showMessage(e.message, 'error');
    document.querySelector('#login-link').hidden = e.status !== 401;
  }
}

loadCart();
