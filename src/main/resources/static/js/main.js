// 메인: 상품 목록 조회 (GET /products)

let currentSort = 'id,desc';

async function loadProducts(pageNumber) {
  showMessage('상품을 불러오는 중입니다.');
  try {
    // 1. 서버에 상품 목록 요청
    const query = new URLSearchParams({ page: pageNumber - 1, size: 10, sort: currentSort });
    const page = await api(`/products?${query}`);

    // 2. 받은 상품을 카드로 만들어 화면에 넣기
    document.querySelector('#products').replaceChildren(...page.content.map(createProductCard));
    renderPagination(page, loadProducts);
    showMessage(page.content.length ? '' : '등록된 상품이 없습니다.');
  } catch (e) {
    showMessage(e.message, 'error');
  }
}

// 정렬 버튼을 누르면 1페이지부터 다시 조회
document.querySelectorAll('[data-sort]').forEach((button) => {
  button.addEventListener('click', () => {
    currentSort = button.dataset.sort;
    document.querySelectorAll('[data-sort]').forEach((other) => {
      other.setAttribute('aria-pressed', String(other === button));
    });
    loadProducts(1);
  });
});

loadProducts(1);
