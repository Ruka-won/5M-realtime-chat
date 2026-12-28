// 관리자 상품 목록 (GET /admin/products), 판매 상태 변경 (PATCH /admin/products/{id}/status),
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
        `${formatPrice(product.price)} · 재고 ${product.stock}개 · ${STATUS_NAMES[product.status]}`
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

    // 서버가 아직 상태 조건을 지원하지 않으면 전체가 오므로 그 사실을 알려 준다
    const status = filter.status.value;
    if (status && page.content.some((product) => product.status !== status)) {
      showMessage('상태별 조회는 아직 준비 중이라 전체 상품을 보여 줍니다.');
    } else showMessage(page.content.length ? '' : '상품이 없습니다.');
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
    let changed = false;
    // 명세서의 상태 변경 API는 판매중·품절만 받는다
    if (status !== 'PENDING') {
      changed = await api(`/admin/products/${product.id}/status`, 'PATCH', { status }).then(() => true, (e) => {
        if (!e.notReady) throw e;
        return false;
      });
    }
    // 판매 대기로 바꾸거나 상태 변경 API가 아직 없으면 상품 수정 API로 바꾼다
    if (!changed) {
      const detail = await api(`/admin/products/${product.id}`);
      await api(`/admin/products/${product.id}`, 'PATCH', { ...detail, status });
    }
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
