// 관리자 문의 목록 (GET /admin/chat-rooms)

const filter = document.querySelector('#filter');

async function loadRooms(pageNumber) {
  try {
    const page = await api(`/admin/chat-rooms?${toQuery(filter, pageNumber)}`);
    document.querySelector('#rooms').replaceChildren(...page.content.map((room) => {
      const sub = [room.userName, room.productSummary, room.lastMessage].filter(Boolean).join(' · ');
      const title = [room.userName, formatOrderNumber(room)].filter(Boolean).join(' · ');
      const row = createRow(formatOrderNumber(room), sub, `${chatUrl(room.chatRoomId, title)}&from=admin`);
      return row;
    }));
    renderPagination(page, loadRooms);
    showMessage(page.content.length ? '' : '문의 내역이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

onFilterChange(filter, loadRooms);
loadRooms(1);
