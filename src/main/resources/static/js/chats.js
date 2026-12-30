// 내 문의 목록 (GET /chat-rooms)

async function loadRooms(pageNumber) {
  try {
    const page = await api(`/chat-rooms?page=${pageNumber - 1}&size=10`);
    document.querySelector('#rooms').replaceChildren(...page.content.map((room) => {
      const row = createRow(formatOrderNumber(room), room.lastMessage || '아직 메시지가 없습니다.', chatUrl(room.chatRoomId, formatOrderNumber(room)));
      row.append(element('div', 'row-sub', formatDate(room.lastMessageAt)));
      return row;
    }));
    renderPagination(page, loadRooms);
    showMessage(page.content.length ? '' : '문의 내역이 없습니다.');
  } catch (e) {
    showError(e);
  }
}

loadRooms(1);
