// 검색: 상품 검색 (GET /products?keyword=), 인기 검색어 (GET /search/popular)

const keyword = (new URLSearchParams(location.search).get('keyword') || '').trim();

// ==== 최근 검색어: 서버가 아니라 이 브라우저에만 저장한다 ====

function getRecentKeywords() {
  return JSON.parse(localStorage.getItem('recentKeywords') || '[]');
}

function saveRecentKeywords(keywords) {
  localStorage.setItem('recentKeywords', JSON.stringify(keywords.slice(0, 10)));
}

function renderRecentKeywords() {
  const box = document.querySelector('#recent');
  const keywords = getRecentKeywords();
  box.replaceChildren();
  if (!keywords.length) {
    box.append(element('span', 'message', '최근 검색어가 없습니다.'));
    return;
  }
  keywords.forEach((word) => {
    const chip = element('span', 'chip');
    chip.style.cssText = 'display:inline-flex;align-items:center;gap:8px';
    const link = element('a', '', word);
    link.href = `/search.html?keyword=${encodeURIComponent(word)}`;
    const remove = element('button', 'link-button', '×');
    remove.type = 'button';
    remove.setAttribute('aria-label', `${word} 삭제`);
    remove.addEventListener('click', () => {
      saveRecentKeywords(getRecentKeywords().filter((other) => other !== word));
      renderRecentKeywords();
    });
    chip.append(link, remove);
    box.append(chip);
  });
}

// ==== 인기 검색어 ====

async function loadPopularKeywords() {
  const list = document.querySelector('#popular');
  try {
    const keywords = await api('/search/popular');
    list.replaceChildren(...keywords.map((item) => {
      const row = element('li');
      const link = element('a', '', item.keyword);
      link.href = `/search.html?keyword=${encodeURIComponent(item.keyword)}`;
      row.append(link);
      return row;
    }));
    if (!keywords.length) list.replaceWith(element('p', 'message', '아직 인기 검색어가 없습니다.'));
  } catch (e) {
    list.replaceWith(element('p', 'message error', e.message));
  }
}

// ==== 검색 결과 ====

async function loadResults(pageNumber) {
  try {
    const query = new URLSearchParams({ keyword, page: pageNumber - 1, size: 10 });
    const page = await api(`/products?${query}`);
    document.querySelector('#products').replaceChildren(...page.content.map(createProductCard));
    renderPagination(page, loadResults);
    showMessage(page.totalElements
      ? `'${keyword}' 검색 결과 ${page.totalElements}건`
      : `'${keyword}'에 대한 결과가 없습니다.`);
  } catch (e) {
    showMessage(e.message, 'error');
  }
}

async function start() {
  document.querySelector('#keyword').value = keyword;
  if (keyword) {
    saveRecentKeywords([keyword, ...getRecentKeywords().filter((other) => other !== keyword)]);
    // 이번 검색까지 인기 검색어에 반영되도록 검색을 먼저 끝낸다
    await loadResults(1);
  }
  renderRecentKeywords();
  loadPopularKeywords();
}

start();
