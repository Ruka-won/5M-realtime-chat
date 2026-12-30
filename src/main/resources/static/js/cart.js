// 장바구니 조회 (GET /carts), 수량 변경 (PATCH /carts/items/{id}), 삭제 (DELETE /carts/items/{id})

async function loadCart() {
  try {
    // 서버가 허용하는 최대 개수(100개)까지 한 번에 가져온다
    const cart = await api('/carts?size=100');
    const items = cart.items.content;

    document.querySelector('#items').replaceChildren(...items.map(createCartRow));

    const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
    document.querySelector('#total').textContent = formatPrice(total);
    document.querySelector('#checkout').hidden = !items.length;
    document.querySelector('#cart').hidden = false;
    showMessage(items.length ? '' : '장바구니가 비어 있습니다.');
  } catch (e) {
    showError(e);
  }
}

function createCartRow(item) {
  const row = createRow(item.name, `${formatPrice(item.price)} · ${STATUS_NAMES[item.status]}`, `/product.html?id=${item.productId}`);

  const quantity = element('div', 'quantity');
  const minus = createButton('−', 'white', () => changeQuantity(item, item.quantity - 1));
  const plus = createButton('+', 'white', () => changeQuantity(item, item.quantity + 1));
  minus.setAttribute('aria-label', `${item.name} 수량 빼기`);
  plus.setAttribute('aria-label', `${item.name} 수량 더하기`);
  minus.hidden = item.quantity <= 1;
  quantity.append(minus, element('span', 'quantity-number', `${item.quantity}개`), plus);

  row.append(
    quantity,
    element('div', 'price', formatPrice(item.price * item.quantity)),
    createButton('삭제', 'white', () => deleteItem(item))
  );
  return row;
}

async function changeQuantity(item, quantity) {
  try {
    await api(`/carts/items/${item.cartItemId}`, 'PATCH', { quantity });
    await loadCart();
  } catch (e) {
    showError(e);
  }
}

async function deleteItem(item) {
  try {
    await api(`/carts/items/${item.cartItemId}`, 'DELETE');
    await loadCart();
  } catch (e) {
    showError(e);
  }
}

loadCart();
