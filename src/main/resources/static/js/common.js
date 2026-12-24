// 모든 화면이 같이 쓰는 함수 모음

const STATUS_NAMES = { PENDING: '판매 대기', ON_SALE: '판매중', SOLDOUT: '품절' };

// ==== 서버 호출 ====

/**
 * 서버 API를 호출하고 응답의 data만 돌려준다.
 * 실패하면 서버가 보낸 메시지를 담은 Error를 던진다.
 */
async function api(path, method = 'GET', body = null) {
  const headers = {};
  const token = localStorage.getItem('accessToken');

  // 로그인했으면 출입증(JWT)을 함께 보낸다
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  if (body) {
    headers['Content-Type'] = 'application/json';
  }

  let response;
  try {
    response = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : null });
  } catch (e) {
    throw new Error('서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.');
  }

  const result = await response.json().catch(() => ({}));

  if (!response.ok) {
    // 입력값 검증 실패면 어떤 칸이 잘못됐는지 함께 보여 준다
    const details = (result.fieldError || []).map((error) => error.message).filter(Boolean);
    const error = new Error(details.length ? details.join('\n') : result.message || '요청을 처리하지 못했습니다.');
    error.status = response.status;
    throw error;
  }
  return result.data;
}

// ==== 화면 그리기 ====

/**
 * HTML 요소를 만든다. 글자는 textContent로 넣어서
 * 상품명에 HTML 태그가 있어도 실행되지 않고 글자로만 보인다.
 */
function element(tag, className = '', text = '') {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== '') node.textContent = text;
  return node;
}

function showMessage(text, type = '') {
  const message = document.querySelector('#message');
  message.textContent = text;
  message.className = `message ${type}`;
}

function formatPrice(price) {
  return `${Number(price).toLocaleString('ko-KR')}원`;
}

/** 사진 칸을 만든다. 주소가 없거나 사진을 못 불러오면 안내 글자가 보인다. */
function createPhoto(imageUrl, name) {
  const photo = element('div', 'photo', '사진 없음');
  if (imageUrl) {
    const image = document.createElement('img');
    image.src = imageUrl;
    image.alt = name;
    image.addEventListener('error', () => image.remove());
    photo.append(image);
  }
  return photo;
}

/** 특가, 품절, 판매 대기 표시를 만든다. */
function createBadges(product) {
  const badges = element('div', 'badges');
  if (product.saleType === 'SPECIAL') badges.append(element('span', 'badge special', '특가'));
  if (product.status === 'SOLDOUT') badges.append(element('span', 'badge soldout', '품절'));
  if (product.status === 'PENDING') badges.append(element('span', 'badge', '판매 대기'));
  return badges;
}

function createProductCard(product) {
  const card = element('a', 'card');
  card.href = `/product.html?id=${product.id}`;
  card.append(
    createPhoto(product.imageUrl, product.name),
    createBadges(product),
    element('div', 'card-name', product.name),
    element('div', 'price', formatPrice(product.price))
  );
  return card;
}

/**
 * 페이지 버튼을 그린다.
 * 응답의 currentPage는 1부터, 요청의 page는 0부터 시작하므로
 * 여기서는 1부터 세고 요청할 때 1을 뺀다.
 */
function renderPagination(page, onMove) {
  const box = document.querySelector('#pagination');
  box.replaceChildren();
  if (page.totalPages <= 1) return;

  const addButton = (text, target, label, disabled = false) => {
    const button = element('button', '', text);
    button.type = 'button';
    button.disabled = disabled;
    button.setAttribute('aria-label', label);
    if (target === page.currentPage) button.setAttribute('aria-current', 'page');
    button.addEventListener('click', () => onMove(target));
    box.append(button);
  };

  // 현재 페이지 앞뒤로 최대 5개만 보여 준다
  const start = Math.max(1, Math.min(page.currentPage - 2, page.totalPages - 4));
  const end = Math.min(page.totalPages, start + 4);

  addButton('‹', page.currentPage - 1, '이전 페이지', page.currentPage <= 1);
  for (let number = start; number <= end; number++) {
    addButton(String(number), number, `${number}페이지`);
  }
  addButton('›', page.currentPage + 1, '다음 페이지', page.currentPage >= page.totalPages);
}

// ==== 상단 메뉴 ====

function renderHeader() {
  const isLoggedIn = Boolean(localStorage.getItem('accessToken'));
  const isAdmin = localStorage.getItem('isAdmin') === 'true';

  const inner = element('div', 'header-inner');
  const logo = element('a', 'logo', '과일상점');
  logo.href = '/';

  const menu = element('nav', 'menu');
  const addLink = (text, href) => {
    const link = element('a', '', text);
    link.href = href;
    menu.append(link);
  };

  addLink('검색', '/search.html');
  addLink('장바구니', '/cart.html');
  // 메뉴를 숨기는 것은 편의일 뿐이다. 실제 권한 검사는 서버가 해야 한다.
  if (isAdmin) addLink('상품 관리', '/admin-products.html');

  if (isLoggedIn) {
    const logout = element('button', 'link-button', '로그아웃');
    logout.type = 'button';
    logout.addEventListener('click', () => {
      localStorage.removeItem('accessToken');
      localStorage.removeItem('isAdmin');
      location.href = '/';
    });
    menu.append(logout);
  } else {
    addLink('로그인', '/login.html');
  }

  inner.append(logo, menu);
  const header = element('header', 'header');
  header.append(inner);
  document.body.prepend(header);
}

renderHeader();
