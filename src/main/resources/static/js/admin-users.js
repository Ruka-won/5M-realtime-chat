// 회원 목록 (GET /admin/users), 관리자 승인·거부 (PATCH /admin/users/{id}/admin-status),
// 관리자 해제 (DELETE /admin/users/{id}/admin), 회원 삭제 (DELETE /admin/users/{id})

const filter = document.querySelector('#filter');
const ROLE_NAMES = { USER: '회원', ADMIN: '관리자', SUPER_ADMIN: '최고 관리자' };
const isSuperAdmin = getLoginUser()?.role === 'SUPER_ADMIN';
let currentPage = 1;

async function loadUsers(pageNumber) {
  currentPage = pageNumber;
  try {
    const page = await api(`/admin/users?${toQuery(filter, pageNumber)}`);
    document.querySelector('#users').replaceChildren(...page.content.map(createUserRow));
    renderPagination(page, loadUsers);
    showMessage(page.content.length ? '' : '회원이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

function createUserRow(user) {
  const row = createRow(user.name, user.email);
  row.append(element('span', 'badge', ROLE_NAMES[user.role]));
  if (user.adminStatus === 'PENDING') row.append(element('span', 'badge special', '관리자 승인 대기'));
  if (user.adminStatus === 'REJECTED') row.append(element('span', 'badge soldout', '관리자 요청 거부됨'));

  const url = `/admin/users/${user.userId}`;
  // 지금 바꿀 수 있는 권한만 선택 창에 보여 준다. 승인과 거부는 최고 관리자만 할 수 있다
  const choices = [];
  if (isSuperAdmin && ['PENDING', 'REJECTED'].includes(user.adminStatus)) {
    choices.push(['관리자로 승인', () => change(null, `${url}/admin-status`, 'PATCH', { status: 'APPROVED' })]);
  }
  if (isSuperAdmin && user.adminStatus === 'PENDING') {
    choices.push(['관리자 요청 거부', () => reject(user, url)]);
  }
  if (user.role === 'ADMIN') {
    choices.push(['일반 회원으로 변경', () => change(null, `${url}/admin`, 'DELETE')]);
  }
  if (choices.length) {
    row.append(createButton('권한 변경', 'yellow', () => openChoices(`${user.name} 님 권한 변경`, choices)));
  }
  if (user.role === 'USER') {
    row.append(createButton('회원 삭제', 'red', () => change(
      `${user.name} 님을 삭제할까요?`, url, 'DELETE')));
  }
  return row;
}

async function reject(user, url) {
  const reason = prompt(`${user.name} 님의 요청을 거부하는 이유를 입력해 주세요. (255자 이내)`);
  if (reason === null) return; // 취소를 누른 경우
  await change(null, `${url}/admin-status`, 'PATCH', { status: 'REJECTED', reason: reason.trim() });
}

async function change(question, url, method, body = null) {
  if (question && !confirm(question)) return;
  try {
    await api(url, method, body);
    await loadUsers(currentPage);
    showMessage('처리했습니다.', 'success');
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadUsers);
loadUsers(1);
