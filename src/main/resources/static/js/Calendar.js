let nickname      = '';
let dateStatusMap = {};
let isDragging    = false;
let dragMode      = null;

window.addEventListener('DOMContentLoaded', () => {
    const savedNickname = sessionStorage.getItem('nickname_' + ROOM_CODE);
    if (savedNickname) {
        nickname = savedNickname;
        enterRoom();
    } else {
        document.getElementById('nicknameModal').style.display = 'flex';
        document.getElementById('nicknameInput').focus();
    }
});

function submitNickname() {
    const input = document.getElementById('nicknameInput').value.trim();
    if (!input) {
        alert('닉네임을 입력해주세요!');
        return;
    }
    nickname = input;
    sessionStorage.setItem('nickname_' + ROOM_CODE, nickname);
    document.getElementById('nicknameModal').style.display = 'none';
    enterRoom();
}

async function enterRoom() {
    document.getElementById('nicknameDisplay').textContent = `👤 ${nickname}`;
    await loadExistingSchedule();
    renderCalendar();  // 모드 버튼 없음
}

document.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        const modal = document.getElementById('nicknameModal');
        if (modal && modal.style.display !== 'none') {
            submitNickname();
        }
    }
});

async function loadExistingSchedule() {
    try {
        const res = await fetch(
            `/api/room/${ROOM_CODE}/schedule/${encodeURIComponent(nickname)}`);
        if (!res.ok) return;
        const data = await res.json();
        for (const [date, isAvailable] of Object.entries(data)) {
            dateStatusMap[date] = isAvailable ? 'available' : 'unavailable';
        }
    } catch (e) {
        console.error('기존 일정 로드 실패:', e);
    }
}

function renderCalendar() {
    const wrapper = document.getElementById('calendarWrapper');
    wrapper.innerHTML = '';

    const start  = new Date(START_DATE);
    const end    = new Date(END_DATE);
    const cursor = new Date(start);

    let currentMonth = null;
    let monthGrid    = null;

    while (cursor <= end) {
        const monthKey = `${cursor.getFullYear()}-${cursor.getMonth()}`;

        if (monthKey !== currentMonth) {
            currentMonth = monthKey;

            const section = document.createElement('div');
            section.className = 'month-section';

            const monthTitle = document.createElement('h3');
            monthTitle.className = 'month-title';
            monthTitle.textContent =
                `${cursor.getFullYear()}년 ${cursor.getMonth() + 1}월`;
            section.appendChild(monthTitle);

            const dayHeaders = ['일','월','화','수','목','금','토'];
            const headerRow  = document.createElement('div');
            headerRow.className = 'calendar-header-row';
            dayHeaders.forEach(d => {
                const cell = document.createElement('div');
                cell.className = 'calendar-header-cell';
                cell.textContent = d;
                headerRow.appendChild(cell);
            });
            section.appendChild(headerRow);

            monthGrid = document.createElement('div');
            monthGrid.className = 'calendar-grid';

            const firstDay =
                new Date(cursor.getFullYear(), cursor.getMonth(), 1);
            for (let i = 0; i < firstDay.getDay(); i++) {
                const blank = document.createElement('div');
                blank.className = 'calendar-cell blank';
                monthGrid.appendChild(blank);
            }

            section.appendChild(monthGrid);
            wrapper.appendChild(section);
        }

        const dateStr = toDateString(cursor);
        const cell    = document.createElement('div');
        cell.className = 'calendar-cell';
        cell.dataset.date = dateStr;

        const dayNum = document.createElement('span');
        dayNum.className = 'day-number';
        dayNum.textContent = cursor.getDate();
        cell.appendChild(dayNum);

        applyStatus(cell, dateStatusMap[dateStr] || 'none');

        // 클릭: none→available→unavailable→none 순환
        cell.addEventListener('click', () => handleCellClick(cell, dateStr));

        // 드래그: 시작 셀 상태 기준으로 범위 적용
        cell.addEventListener('mousedown', (e) => handleDragStart(e, cell, dateStr));
        cell.addEventListener('mouseenter', () => handleDragEnter(cell, dateStr));

        monthGrid.appendChild(cell);
        cursor.setDate(cursor.getDate() + 1);
    }

    document.addEventListener('mouseup', handleDragEnd);
}

/**
 * 클릭 시 상태 순환
 * none → available → unavailable → none
 */
function handleCellClick(cell, dateStr) {
    if (isDragging) return;

    const current = dateStatusMap[dateStr] || 'none';
    let next;

    if (current === 'none')        next = 'available';
    else if (current === 'available') next = 'unavailable';
    else                           next = 'none';

    applyAndSave(cell, dateStr, next);
}

function handleDragStart(e, cell, dateStr) {
    e.preventDefault();
    isDragging = true;

    // 드래그 시작 셀의 다음 상태로 드래그 모드 결정
    const current = dateStatusMap[dateStr] || 'none';
    if (current === 'none')           dragMode = 'available';
    else if (current === 'available') dragMode = 'unavailable';
    else                              dragMode = 'none';

    applyAndSave(cell, dateStr, dragMode);
}

function handleDragEnter(cell, dateStr) {
    if (!isDragging || dragMode === null) return;
    applyAndSave(cell, dateStr, dragMode);
}

function handleDragEnd() {
    isDragging = false;
    dragMode   = null;
}

async function applyAndSave(cell, dateStr, status) {
    if (dateStatusMap[dateStr] === status) return;
    dateStatusMap[dateStr] = status;
    applyStatus(cell, status);

    if (status === 'none') {
        try {
            await fetch(`/api/room/${ROOM_CODE}/schedule`, {
                method: 'DELETE',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ nickname, date: dateStr })
            });
        } catch (e) {
            console.error('삭제 실패:', e);
        }
        return;
    }

    try {
        await fetch(`/api/room/${ROOM_CODE}/schedule`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                nickname,
                date: dateStr,
                available: status === 'available'
            })
        });
    } catch (e) {
        console.error('저장 실패:', e);
    }
}

function applyStatus(cell, status) {
    cell.classList.remove('available', 'unavailable', 'none');
    cell.classList.add(status);
}

function toDateString(date) {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
}