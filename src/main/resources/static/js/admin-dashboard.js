// 관리자 대시보드 (GET /admin/dashboard?from=&to=)

const period = document.querySelector('#period');

/** 날짜를 2026-12-28 형식으로 바꾼다. */
function toDateText(date) {
  const pad = (number) => String(number).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

async function loadDashboard() {
  const dashboard = document.querySelector('#dashboard');
  if (period.from.value > period.to.value) {
    showMessage('시작일이 종료일보다 늦습니다.', 'error');
    return;
  }
  try {
    const query = new URLSearchParams({ from: period.from.value, to: period.to.value });
    const data = await api(`/admin/dashboard?${query}`);
    document.querySelector('#sales').textContent = formatPrice(data.sales);
    document.querySelector('#order-count').textContent = `${data.orderCount}건`;
    document.querySelector('#refund-count').textContent = `${data.refundCount}건`;
    // 매출이 가장 큰 날을 100%로 놓고 막대 길이를 정한다
    const max = Math.max(1, ...data.daily.map((day) => day.sales));
    document.querySelector('#daily').replaceChildren(...data.daily.map((day) => {
      const row = element('div', 'bar-row');
      const track = element('div');
      const bar = element('div', 'bar');
      bar.style.width = `${Math.max(0, day.sales) / max * 100}%`;
      track.append(bar);
      row.append(element('div', '', day.date), track, element('div', 'value', formatPrice(day.sales)));
      return row;
    }));
    dashboard.hidden = false;
    showMessage(data.daily.length ? '' : '이 기간에는 매출이 없습니다.');
  } catch (e) {
    dashboard.hidden = true;
    showError(e);
  }
}

period.addEventListener('submit', (event) => {
  event.preventDefault();
  loadDashboard();
});

// 처음에는 이번 달 1일부터 오늘까지 조회한다
const today = new Date();
period.from.value = toDateText(new Date(today.getFullYear(), today.getMonth(), 1));
period.to.value = toDateText(today);
loadDashboard();
