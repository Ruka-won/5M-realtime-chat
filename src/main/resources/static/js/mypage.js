// 마이페이지: 내 정보 (GET, PATCH, DELETE /users/me), 관리자 권한 요청 (POST /users/me/admin-request)

const updateForm = document.querySelector('#update-form');
const withdrawForm = document.querySelector('#withdraw-form');

/** 마이페이지(mypage), 내 정보 변경(update-form), 회원 탈퇴(withdraw-form) 중 하나만 보여 준다. */
function showView(id, title) {
  ['mypage', 'update-form', 'withdraw-form'].forEach((view) => {
    document.querySelector(`#${view}`).hidden = view !== id;
  });
  document.querySelector('#title').textContent = title;
  showMessage('');
}

document.querySelector('#open-update').addEventListener('click', () => showView('update-form', '내 정보 변경'));
document.querySelector('#open-withdraw').addEventListener('click', () => showView('withdraw-form', '회원 탈퇴'));
document.querySelectorAll('.close').forEach((button) => button.addEventListener('click', () => {
  updateForm.reset();
  withdrawForm.reset();
  showView('mypage', '마이페이지');
}));

async function loadInfo() {
  const box = document.querySelector('#info');
  try {
    const me = await api('/users/me');
    box.replaceChildren(
      element('div', '', `이름: ${me.name}`),
      element('div', '', `이메일: ${me.email}`),
      element('div', '', `전화번호: ${me.phone}`)
    );
  } catch (e) {
    box.replaceChildren(element('div', 'message', e.message));
    if (e.needLogin) {
      document.querySelector('#mypage').hidden = true;
      showError(e);
    }
  }
}

document.querySelector('#admin-request').addEventListener('click', async (event) => {
  event.target.disabled = true;
  try {
    await api('/users/me/admin-request', 'POST');
    showMessage('관리자 권한을 요청했습니다. 승인을 기다려 주세요.', 'success');
  } catch (e) {
    event.target.disabled = false;
    showError(e);
  }
});

updateForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const password = updateForm.password.value;
  const phone = updateForm.phone.value.replaceAll('-', '');

  if (password !== updateForm.passwordConfirm.value) {
    showMessage('비밀번호가 서로 다릅니다.', 'error');
    return;
  }
  // 입력한 항목만 보낸다
  const body = {};
  if (password) body.password = password;
  if (phone) body.phone = phone;
  if (!password && !phone) {
    showMessage('바꿀 내용을 입력해 주세요.', 'error');
    return;
  }

  try {
    await api('/users/me', 'PATCH', body);
    updateForm.reset();
    await loadInfo();
    showView('mypage', '마이페이지');
    showMessage('내 정보가 변경되었습니다.', 'success');
  } catch (e) {
    showError(e);
  }
});

withdrawForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (!confirm('정말 탈퇴할까요?')) return;
  try {
    await api('/users/me', 'DELETE', { password: withdrawForm.password.value });
    logout();
    alert('탈퇴가 완료되었습니다.');
    location.href = '/';
  } catch (e) {
    showError(e);
  }
});

const user = getLoginUser();
if (user) {
  showView('mypage', '마이페이지');
  document.querySelector('#admin-request').hidden = user.role !== 'USER'; // 이미 관리자면 필요 없다
  loadInfo();
} else {
  showError({ message: '로그인이 필요합니다.', needLogin: true });
}
