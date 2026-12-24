// 상품 등록 (POST /admin/products), 상품 수정 (PATCH /admin/products/{id})
// 주소에 ?id=1 이 있으면 수정, 없으면 등록 화면으로 동작한다

const productId = new URLSearchParams(location.search).get('id');
const form = document.querySelector('#product-form');

function renderPreview() {
  document.querySelector('#preview').replaceChildren(createPhoto(form.imageUrl.value.trim(), '사진 미리 보기'));
}

async function loadProduct() {
  try {
    const product = await api(`/admin/products/${productId}`);
    ['name', 'description', 'price', 'stock', 'imageUrl', 'status', 'saleType'].forEach((field) => {
      form[field].value = product[field] ?? '';
    });
    renderPreview();
  } catch (e) {
    // 기존 값을 못 불러왔는데 저장하면 빈 값으로 덮어쓰게 되므로 막는다
    form.querySelector('#submit').disabled = true;
    showMessage(e.message, 'error');
  }
}

form.imageUrl.addEventListener('change', renderPreview);

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const body = {
    name: form.name.value.trim(),
    description: form.description.value.trim(),
    price: Number(form.price.value),
    stock: Number(form.stock.value),
    imageUrl: form.imageUrl.value.trim() || null,
    status: form.status.value,
    saleType: form.saleType.value
  };

  try {
    if (productId) {
      await api(`/admin/products/${productId}`, 'PATCH', body);
    } else {
      await api('/admin/products', 'POST', body);
    }
    location.href = '/admin-products.html';
  } catch (e) {
    showMessage(e.message, 'error');
  }
});

renderPreview();
if (productId) {
  document.title = '상품 수정 | 과일상점';
  document.querySelector('#title').textContent = '상품 수정';
  document.querySelector('#submit').textContent = '수정하기';
  loadProduct();
}
