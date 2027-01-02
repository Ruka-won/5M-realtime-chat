// 관리자 상품 목록 (GET /admin/products), 판매 상태 변경 (PATCH /admin/products/{id}),
// 상품 삭제 (DELETE /admin/products/{id})

const filter = document.querySelector('#filter');
let currentPage = 1;

async function loadProducts(pageNumber) {
  currentPage = pageNumber;
  try {
    const page = await api(`/admin/products?${toQuery(filter, pageNumber)}`);

    document.querySelector('#products').replaceChildren(...page.content.map((product) => {
      const row = createRow(
        `${product.id}. ${product.name}`,
        `${formatPrice(product.price)} · 재고 ${product.stock}개 · ${STATUS_NAMES[product.status]}${product.saleType === 'SPECIAL' ? ' · 특가' : ''}`
      );
      const edit = element('a', 'button white small', '수정');
      edit.href = `/admin-product-form.html?id=${product.id}`;
      row.append(
        createButton('상태 변경', 'yellow', () => openStatusChoices(product)),
        edit,
        createButton('삭제', 'red', () => deleteProduct(product))
      );
      return row;
    }));
    renderPagination(page, loadProducts);
    showMessage(page.content.length ? '' : '상품이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

function openStatusChoices(product) {
  const choices = Object.entries(STATUS_NAMES)
    .filter(([status]) => status !== product.status)
    .map(([status, name]) => [name, () => changeStatus(product, status)]);
  openChoices(`${product.name} 상태 변경`, choices);
}

async function changeStatus(product, status) {
  try {
    // 수정 API는 모든 값을 받으므로 기존 값을 불러와 상태만 바꿔 보낸다
    const detail = await api(`/admin/products/${product.id}`);
    await api(`/admin/products/${product.id}`, 'PATCH', { ...detail, status });
    await loadProducts(currentPage);
  } catch (e) {
    showError(e);
  }
}

async function deleteProduct(product) {
  if (!confirm(`'${product.name}' 상품을 삭제할까요? 되돌릴 수 없습니다.`)) return;
  try {
    await api(`/admin/products/${product.id}`, 'DELETE');
    await loadProducts(currentPage);
    showMessage('상품을 삭제했습니다.', 'success');
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadProducts);
loadProducts(1);
