async function loadResult() {
    try {
        const res = await fetch(`/api/room/${ROOM_CODE}/result`);
        if (!res.ok) throw new Error('서버 오류');
        const data = await res.json();
        renderResultCalendar(data);
        renderResultTable(data);
    } catch (e) {
        console.error('결과 로드 실패:', e);
        document.getElementById('resultCalendar').innerHTML =
            '<p class="error">결과를 불러오지 못했어요. 새로고침 해주세요.</p>';
    }
}

function renderResultCalendar(data) {
    const wrapper = document.getElementById('resultCalendar');
    wrapper.innerHTML = '';

    const dataMap = {};
    data.forEach(d => { dataMap[d.date] = d; });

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
        cell.className = 'calendar-cell result-cell';

        const dayNum = document.createElement('span');
        dayNum.className = 'day-number';
        dayNum.textContent = cursor.getDate();
        cell.appendChild(dayNum);

        const info = dataMap[dateStr];

        if (info && info.totalCount > 0) {
            const ratio = info.availableCount / info.totalCount;
            const r = Math.round(lerp(220, 22,  ratio));
            const g = Math.round(lerp(252, 163, ratio));
            const b = Math.round(lerp(231, 74,  ratio));
            cell.style.backgroundColor = `rgb(${r},${g},${b})`;
            cell.style.color = ratio >= 0.5 ? '#fff' : '#14532d';

            const badge = document.createElement('span');
            badge.className = 'result-badge';
            badge.textContent = `${info.availableCount}/${info.totalCount}`;
            cell.appendChild(badge);
            cell.title =
                `가능 ${info.availableCount}명 / 불가능 ${info.unavailableCount}명`;
        } else {
            cell.style.backgroundColor = '#f3f4f6';
            cell.style.color = '#9ca3af';
        }

        monthGrid.appendChild(cell);
        cursor.setDate(cursor.getDate() + 1);
    }
}

function lerp(a, b, t) {
    return a + (b - a) * t;
}

function renderResultTable(data) {
    const wrapper = document.getElementById('resultTableWrapper');

    const filtered = data
        .filter(d => d.totalCount > 0)
        .sort((a, b) => b.availableCount - a.availableCount);

    if (filtered.length === 0) {
        wrapper.innerHTML =
            '<p class="no-data">아직 응답한 참여자가 없어요.</p>';
        return;
    }

    let html = `
        <h3 class="table-title">📊 날짜별 상세 현황</h3>
        <table class="result-table">
            <thead>
                <tr>
                    <th>날짜</th>
                    <th>가능 🟢</th>
                    <th>불가능 🔴</th>
                    <th>전체</th>
                    <th>가능 비율</th>
                </tr>
            </thead>
            <tbody>
    `;

    filtered.forEach(d => {
        const ratio   = d.totalCount > 0
            ? Math.round((d.availableCount / d.totalCount) * 100) : 0;
        const dateObj = new Date(d.date);
        const days    = ['일','월','화','수','목','금','토'];
        const dateStr =
            `${dateObj.getMonth()+1}/${dateObj.getDate()} (${days[dateObj.getDay()]})`;
        const r = Math.round(lerp(220, 22,  ratio / 100));
        const g = Math.round(lerp(252, 163, ratio / 100));
        const b = Math.round(lerp(231, 74,  ratio / 100));
        const bgColor = `rgb(${r},${g},${b})`;

        html += `
            <tr>
                <td>${dateStr}</td>
                <td class="count-available">${d.availableCount}명</td>
                <td class="count-unavailable">${d.unavailableCount}명</td>
                <td>${d.totalCount}명</td>
                <td>
                    <div class="ratio-bar">
                        <div class="ratio-fill"
                             style="width:${ratio}%;background:${bgColor}">
                        </div>
                        <span>${ratio}%</span>
                    </div>
                </td>
            </tr>
        `;
    });

    html += '</tbody></table>';
    wrapper.innerHTML = html;
}

function toDateString(date) {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
}

loadResult();
setInterval(loadResult, 5000);