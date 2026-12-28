// 관리자 상품 목록 (GET /admin/products)

async function loadProducts(pageNumber) {
  try {
    const page = await api(`/admin/products?page=${pageNumber - 1}&size=10`);

    document.querySelector('#products').replaceChildren(...page.content.map((product) => {
      const row = element('div', 'row');
      const main = element('div', 'row-main');
      main.append(
        element('div', 'card-name', `${product.id}. ${product.name}`),
        element('div', 'row-sub', `${formatPrice(product.price)} · 재고 ${product.stock}개 · ${STATUS_NAMES[product.status]}`)
      );
      const edit = element('a', 'button yellow small', '수정');
      edit.href = `/admin-product-form.html?id=${product.id}`;
      row.append(main, edit);
      return row;
    }));
    renderPagination(page, loadProducts);
    showMessage(page.content.length ? '' : '등록된 상품이 없습니다.');
  } catch (e) {
    showMessage(e.message, 'error');
  }
}

loadProducts(1);
