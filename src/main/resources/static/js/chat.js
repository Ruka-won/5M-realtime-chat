// 문의 채팅: 지난 메시지는 REST (GET /chat-rooms/{id}/messages), 새 메시지는 웹소켓(STOMP)으로 주고받는다

const params = new URLSearchParams(location.search);
const chatRoomId = Number(params.get('id'));
const MESSAGES_URL = `/chat-rooms/${chatRoomId}/messages`;
const log = document.querySelector('#chat-log');
const chatForm = document.querySelector('#chat-form');
const moreButton = document.querySelector('#more');
const sendButton = document.querySelector('#send');
const user = getLoginUser();
const messages = new Map(); // 메시지 ID → 메시지. 같은 메시지가 두 번 와도 한 번만 남는다

function addMessages(newMessages) {
  newMessages.forEach((message) => messages.set(message.messageId, message));
  const sorted = [...messages.values()].sort((a, b) => a.messageId - b.messageId);
  document.querySelector('#messages').replaceChildren(...sorted.map((message) => {
    const bubble = element('div', message.senderId === user?.userId ? 'bubble mine' : 'bubble', message.content);
    bubble.append(element('div', 'row-sub', `${message.senderName} · ${formatDate(message.createdAt)}`));
    return bubble;
  }));
}

function scrollToBottom() {
  log.scrollTop = log.scrollHeight;
}

/** 최신 메시지 20개를 가져온다. 연결이 끊겼던 동안 빠진 메시지를 채울 때도 쓴다. */
async function loadLatest() {
  const isFirst = messages.size === 0;
  const result = await api(`${MESSAGES_URL}?size=20`);
  addMessages(result.messages);
  if (isFirst) moreButton.hidden = !result.hasNext;
  scrollToBottom();
}

moreButton.addEventListener('click', async () => {
  try {
    const heightBefore = log.scrollHeight;
    const result = await api(`${MESSAGES_URL}?lastMessageId=${Math.min(...messages.keys())}&size=20`);
    addMessages(result.messages);
    moreButton.hidden = !result.hasNext;
    log.scrollTop += log.scrollHeight - heightBefore; // 보던 위치를 유지한다
  } catch (e) {
    showError(e);
  }
});

function connect() {
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws';
  const client = new StompJs.Client({
    brokerURL: `${protocol}://${location.host}/ws-stomp`,
    connectHeaders: { Authorization: `Bearer ${localStorage.getItem('accessToken')}` },
    reconnectDelay: 5000 // 끊기면 5초 뒤 다시 연결한다
  });

  client.onConnect = async () => {
    client.subscribe(`/sub/chat-rooms/${chatRoomId}`, (frame) => {
      addMessages([JSON.parse(frame.body)]);
      scrollToBottom();
    });
    sendButton.disabled = false;
    showMessage('');
    await loadLatest().catch(showError);
  };
  client.onWebSocketClose = () => {
    sendButton.disabled = true;
    showMessage('연결이 끊겼습니다. 다시 연결하는 중입니다.');
  };
  client.onStompError = (frame) => showMessage(frame.headers.message || '채팅에 연결할 수 없습니다.', 'error');

  chatForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const content = chatForm.content.value.trim();
    if (!content || !client.connected) return;
    client.publish({
      destination: `/pub/chat-rooms/${chatRoomId}/messages`,
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ content })
    });
    chatForm.reset();
  });
  client.activate();
}

async function start() {
  // 목록에서 넘겨준 제목(주문번호 등)을 보여 주고, 들어온 목록으로 돌아가게 한다
  if (params.get('title')) document.querySelector('#title').textContent = `문의 · ${params.get('title')}`;
  if (params.get('from') === 'admin') document.querySelector('#leave').href = '/admin-chats.html';
  try {
    await loadLatest();
    document.querySelector('#chat').hidden = false;
    scrollToBottom();
    connect();
  } catch (e) {
    showError(e);
  }
}

// 채팅 라이브러리(defer)까지 준비된 뒤 시작한다
window.addEventListener('DOMContentLoaded', start);
