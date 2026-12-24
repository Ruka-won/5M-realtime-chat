// 로그인 (POST /auth/login)

document.querySelector('#login-form').addEventListener('submit', async (event) => {
  event.preventDefault(); // 화면이 새로고침되는 기본 동작을 막는다
  const form = new FormData(event.target);
  try {
    const result = await api('/auth/login', 'POST', {
      email: form.get('email'),
      password: form.get('password')
    });

    // 받은 출입증(JWT)을 브라우저에 보관하고, 이후 요청마다 함께 보낸다
    localStorage.setItem('accessToken', result.accessToken);
    localStorage.setItem('isAdmin', String(result.isAdmin));

    // 관리자는 상품 관리 화면, 일반 회원은 메인으로 이동
    location.href = result.isAdmin ? '/admin-products.html' : '/';
  } catch (e) {
    showMessage(e.message, 'error');
  }
});
