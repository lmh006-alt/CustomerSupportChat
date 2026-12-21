const rooms = document.querySelector('#rooms');
const staff = Boolean(rooms);
const customer = document.querySelector('#customer');
const content = document.querySelector('#content');
const form = document.querySelector('#compose');
const send = form.querySelector('button');
const log = document.querySelector('#messages');
const connection = document.querySelector('#status');
const threads = new Map();
const room = staff ? null : crypto.randomUUID();
const clock = new Intl.DateTimeFormat('vi-VN', { timeStyle: 'medium' });

function updateConnection(online) {
    connection.textContent = online ? 'Đã kết nối' : 'Đang kết nối lại…';
    connection.classList.toggle('online', online);
    send.disabled = !online || (staff && !rooms.value);
}

function render(message) {
    const row = document.createElement('article');
    row.classList.toggle('mine', message.staff === staff);
    const meta = document.createElement('small');
    const sender = message.staff ? 'Nhân viên hỗ trợ' : message.customer;
    meta.textContent = sender + ' · ' + clock.format(new Date(message.sentAt));
    const bubble = document.createElement('div');
    bubble.textContent = message.content;
    row.append(meta, bubble);
    log.append(row);
    log.scrollTop = log.scrollHeight;
}

function receive(frame) {
    const message = JSON.parse(frame.body);
    if (staff) {
        if (!threads.has(message.room)) {
            if (rooms.disabled) {
                rooms.replaceChildren();
                rooms.disabled = false;
            }
            const label = message.customer + ' · #' + (threads.size + 1);
            const option = new Option(label, message.room);
            rooms.add(option);
            threads.set(message.room, { option, label, messages: [] });
        }
        const thread = threads.get(message.room);
        thread.messages.push(message);
        if (rooms.value !== message.room) {
            thread.option.text = thread.label + ' (tin mới)';
            return;
        }
        send.disabled = !client.connected;
    }
    log.querySelector('p')?.remove();
    render(message);
}

rooms?.addEventListener('change', () => {
    const thread = threads.get(rooms.value);
    thread.option.text = thread.label;
    log.replaceChildren();
    thread.messages.forEach(render);
    content.value = '';
});

const client = new StompJs.Client({
    webSocketFactory: () => new SockJS('/ws', null, { transports: ['websocket'] }),
    reconnectDelay: 3000,
    onConnect() {
        client.subscribe(staff ? '/topic/support' : '/topic/customer/' + room, receive);
        updateConnection(true);
    },
    onWebSocketClose: () => updateConnection(false)
});

form.addEventListener('submit', event => {
    event.preventDefault();
    if (!client.connected || send.disabled) return;
    if (!staff && !customer.value.trim()) {
        customer.value = '';
        customer.reportValidity();
        return;
    }
    if (!content.value.trim()) {
        content.value = '';
        content.reportValidity();
        return;
    }
    const body = {
        room: staff ? rooms.value : room,
        customer: staff ? threads.get(rooms.value).messages[0].customer : customer.value.trim(),
        content: content.value.trim()
    };
    client.publish({
        destination: staff ? '/app/support' : '/app/customer',
        body: JSON.stringify(body),
        headers: { 'content-type': 'application/json' }
    });
    if (!staff) customer.readOnly = true;
    content.value = '';
    content.focus();
});

client.activate();
