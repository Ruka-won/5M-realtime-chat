// 상품 상세 (GET /products/{id}), 장바구니 담기 (POST /carts/items)

// 주소의 ?id=1 에서 상품 번호를 꺼낸다
const productId = Number(new URLSearchParams(location.search).get('id'));
const quantityInput = document.querySelector('#quantity');

async function loadProduct() {
  try {
    const product = await api(`/products/${productId}`);

    document.title = `${product.name} | 과일상점`;
    document.querySelector('#photo').append(createPhoto(product.imageUrl, product.name));
    document.querySelector('#badges').append(createBadges(product));
    document.querySelector('#name').textContent = product.name;
    document.querySelector('#description').textContent = product.description;
    document.querySelector('#price').textContent = formatPrice(product.price);
    document.querySelector('#stock').textContent = `재고 ${product.stock}개`;

    // 판매 중인 상품만 담을 수 있다
    if (product.status !== 'ON_SALE') {
      const button = document.querySelector('#add-cart');
      button.disabled = true;
      button.textContent = STATUS_NAMES[product.status];
    }
    document.querySelector('#product').hidden = false;
  } catch (e) {
    showMessage(e.message, 'error');
  }
}

function changeQuantity(amount) {
  quantityInput.value = Math.max(1, (Number(quantityInput.value) || 1) + amount);
}

document.querySelector('#minus').addEventListener('click', () => changeQuantity(-1));
document.querySelector('#plus').addEventListener('click', () => changeQuantity(1));

document.querySelector('#cart-form').addEventListener('submit', async (event) => {
  event.preventDefault();
  try {
    await api('/carts/items', 'POST', { productId, quantity: Number(quantityInput.value) });
    showMessage('장바구니에 담았습니다.', 'success');
  } catch (e) {
    showMessage(e.message, 'error');
  }
});

loadProduct();
