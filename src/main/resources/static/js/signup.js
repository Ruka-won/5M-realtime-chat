// 회원가입 (POST /auth/signup)

document.querySelector('#signup-form').addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = new FormData(event.target);

  if (form.get('password') !== form.get('passwordConfirm')) {
    showMessage('비밀번호가 서로 다릅니다.', 'error');
    return;
  }

  try {
    await api('/auth/signup', 'POST', {
      name: form.get('name'),
      email: form.get('email'),
      password: form.get('password'),
      phone: form.get('phone').replaceAll('-', ''),
      birthDate: form.get('birthDate')
    });
    alert('가입이 완료되었습니다. 로그인해 주세요.');
    location.href = '/login.html';
  } catch (e) {
    showMessage(e.message, 'error');
  }
});
