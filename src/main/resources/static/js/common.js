// 모든 화면이 같이 쓰는 함수 모음

const STATUS_NAMES = { PENDING: '판매 대기', ON_SALE: '판매중', SOLDOUT: '품절' };
const ORDER_STATUS_NAMES = {
  PENDING: '결제 대기', PAID: '결제 완료', PREPARING: '상품 준비 중', SHIPPING: '배송 중',
  DELIVERED: '배송 완료', CANCELLED: '주문 취소', REFUNDED: '환불 완료'
};

// ==== 로그인 정보 ====

/**
 * 출입증(JWT)에 적힌 회원 번호와 권한을 꺼낸다. 로그인하지 않았으면 null.
 * 화면을 다르게 보여 주는 용도이고, 실제 권한 검사는 서버가 한다.
 */
function getLoginUser() {
  try {
    const payload = localStorage.getItem('accessToken').split('.')[1];
    const claims = JSON.parse(atob(payload.replaceAll('-', '+').replaceAll('_', '/')));
    return { userId: claims.userId, role: claims.role };
  } catch (e) {
    return null;
  }
}

function logout() {
  localStorage.removeItem('accessToken');
  localStorage.removeItem('isAdmin');
}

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
    // G003(없는 주소), G004(없는 메서드)는 서버 API가 아직 만들어지지 않았다는 뜻이다
    if (result.code === 'G003' || result.code === 'G004') {
      error.notReady = true;
      error.message = '아직 준비 중인 기능입니다.';
    }
    // A002(로그인 필요): 로그인하지 않았거나 출입증이 만료되었으므로 지우고 다시 로그인하게 한다
    if (result.code === 'A002') {
      error.needLogin = true;
      logout();
    }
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

/** 오류 문구를 보여 준다. 로그인이 필요한 오류면 로그인 링크도 붙인다. */
function showError(e) {
  showMessage(e.message, 'error');
  if (e.needLogin) {
    const link = element('a', 'underline', '로그인하기');
    link.href = '/login.html';
    document.querySelector('#message').append(' ', link);
  }
}

function formatPrice(price) {
  return `${Number(price).toLocaleString('ko-KR')}원`;
}

/** 배포 서버는 세계 표준시(UTC), 내 PC에서 켠 서버는 한국 시간으로 저장하므로 구분해서 바꾼다. */
function formatDate(dateTime) {
  if (!dateTime) return '';
  const isLocal = ['localhost', '127.0.0.1'].includes(location.hostname);
  return new Date(isLocal ? dateTime : `${dateTime}Z`)
    .toLocaleString('ko-KR', { dateStyle: 'medium', timeStyle: 'short' });
}

/** 주문번호가 응답에 없으면 주문 ID로 대신 보여 준다. */
function formatOrderNumber(order) {
  return `주문번호 ${order.orderNumber || order.orderId}`;
}

/** 목록 한 줄을 만든다. 오른쪽에 버튼 등을 이어 붙일 수 있다. */
function createRow(title, sub, href = '') {
  const row = element('div', 'row');
  const main = element('div', 'row-main');
  const name = element(href ? 'a' : 'div', 'card-name', title);
  if (href) name.href = href;
  main.append(name, element('div', 'row-sub', sub));
  row.append(main);
  return row;
}

function createButton(text, className, onClick) {
  const button = element('button', `button small ${className}`, text);
  button.type = 'button';
  button.addEventListener('click', async () => {
    button.disabled = true; // 연달아 눌러 두 번 처리되는 것을 막는다
    await onClick();
    button.disabled = false;
  });
  return button;
}

/** 선택 창을 띄운다. choices는 [버튼 글자, 눌렀을 때 할 일] 목록이다. */
function openChoices(title, choices) {
  const dialog = element('dialog', 'dialog');
  const box = element('div', 'stack');
  box.append(element('h2', '', title));
  choices.forEach(([text, onClick]) => box.append(createButton(text, 'yellow', async () => {
    dialog.close();
    await onClick();
  })));
  box.append(createButton('닫기', 'white', () => dialog.close()));
  dialog.append(box);
  dialog.addEventListener('close', () => dialog.remove());
  document.body.append(dialog);
  dialog.showModal();
}

/** 주문의 채팅방을 만들고 이동한다. 이미 있으면 서버가 기존 방을 돌려준다. */
async function openInquiry(order) {
  try {
    const room = await api('/chat-rooms', 'POST', { orderId: order.orderId });
    location.href = chatUrl(room.chatRoomId, formatOrderNumber(order));
  } catch (e) {
    showError(e);
  }
}

/** 채팅방 주소를 만든다. 메시지 API에는 주문번호가 없어서 제목을 주소에 담아 넘긴다. */
function chatUrl(chatRoomId, title) {
  return `/chat.html?${new URLSearchParams({ id: chatRoomId, title })}`;
}

/** 검색 칸에 입력한 값 중 빈 값은 빼고 주소 뒤에 붙일 문자열로 만든다. */
function toQuery(form, pageNumber) {
  const query = new URLSearchParams({ page: pageNumber - 1, size: 10 });
  new FormData(form).forEach((value, name) => {
    if (value.trim()) query.set(name, value.trim());
  });
  return query;
}

/** 검색 버튼을 누르거나 선택 칸을 바꾸면 1페이지부터 다시 조회한다. */
function onFilterChange(form, load) {
  form.addEventListener('submit', (event) => {
    event.preventDefault();
    load(1);
  });
  form.querySelectorAll('select').forEach((select) => select.addEventListener('change', () => load(1)));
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

const ADMIN_MENU = [
  ['대시보드', '/admin-dashboard.html'],
  ['상품 관리', '/admin-products.html'],
  ['주문 관리', '/admin-orders.html'],
  ['회원 관리', '/admin-users.html'],
  ['문의 관리', '/admin-chats.html']
];

function renderHeader() {
  const user = getLoginUser();
  const isAdmin = ['ADMIN', 'SUPER_ADMIN'].includes(user?.role);

  const inner = element('div', 'header-inner');
  const isAdminPage = location.pathname.startsWith('/admin-');
  const logo = element('a', 'logo', isAdminPage ? '과일상점 Admin' : '과일상점');
  logo.href = '/';

  const menu = element('nav', 'menu');
  const addLink = (box, text, href) => {
    const link = element('a', '', text);
    link.href = href;
    if (location.pathname === href) link.setAttribute('aria-current', 'page');
    box.append(link);
  };

  addLink(menu, '검색', '/search.html');
  addLink(menu, '장바구니', '/cart.html');
  if (user) {
    addLink(menu, '주문 내역', '/orders.html');
    addLink(menu, '마이페이지', '/mypage.html');
  }
  // 메뉴를 숨기는 것은 편의일 뿐이다. 실제 권한 검사는 서버가 한다.
  if (isAdmin) addLink(menu, '관리자', '/admin-products.html');

  if (user) {
    const logoutButton = element('button', 'link-button', '로그아웃');
    logoutButton.type = 'button';
    logoutButton.addEventListener('click', () => {
      logout();
      location.href = '/';
    });
    menu.append(logoutButton);
  } else {
    addLink(menu, '로그인', '/login.html');
  }

  inner.append(logo, menu);
  const header = element('header', 'header');
  header.append(inner);
  document.body.prepend(header);

  // 관리자 화면에는 관리 메뉴를 한 줄 더 보여 준다
  if (isAdmin && isAdminPage) {
    const subnav = element('nav', 'subnav');
    subnav.setAttribute('aria-label', '관리자 메뉴');
    ADMIN_MENU.forEach(([text, href]) => addLink(subnav, text, href));
    header.after(subnav);
  }
}

renderHeader();
