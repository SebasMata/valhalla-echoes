function escapeHtml(str) {
    return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;');
}

function formatInlineMarkdown(text) {
    return escapeHtml(text)
        .replace(/&lt;br\s*\/?&gt;/gi, '<br>')
        .replace(/`([^`]+)`/g, '<code>$1</code>')
        .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
        .replace(/(^|[^*])\*([^*]+)\*(?!\*)/g, '$1<em>$2</em>');
}

function splitTableRow(row) {
    let trimmed = row.trim();
    if (trimmed.startsWith('|')) trimmed = trimmed.slice(1);
    if (trimmed.endsWith('|')) trimmed = trimmed.slice(0, -1);
    return trimmed.split('|').map(cell => cell.trim());
}

function isTableSeparator(line) {
    return /^\|?\s*:?-{3,}:?\s*(\|\s*:?-{3,}:?\s*)+\|?$/.test(line.trim());
}

function getColumnAlignments(separatorLine) {
    return splitTableRow(separatorLine).map(cell => {
        if (cell.startsWith(':') && cell.endsWith(':')) return 'center';
        if (cell.endsWith(':')) return 'right';
        return 'left';
    });
}

function getKanbanColumnType(headerText) {
    const normalized = headerText.trim().toLowerCase();
    if (normalized === 'to do' || normalized === 'todo') return 'todo';
    if (normalized === 'wip' || normalized === 'in progress') return 'wip';
    if (normalized === 'done' || normalized === 'completed') return 'done';
    return '';
}

function renderMarkdownTable(headers, alignments, rows) {
    const colTypes = headers.map(getKanbanColumnType);
    const isKanban = colTypes.filter(Boolean).length >= 2;

    if (isKanban) {
        const columnsHtml = headers.map((header, colIdx) => {
            const colType = colTypes[colIdx] || 'default';
            const cards = rows
                .map(row => (row[colIdx] || '').trim())
                .filter(cell => cell.length > 0);

            const cardsHtml = cards.length > 0
                ? cards.map(cell => `<div class="gh-kanban-card">${formatInlineMarkdown(cell)}</div>`).join('')
                : '<div class="gh-kanban-empty">No items</div>';

            return `
                <div class="gh-kanban-col" data-col="${colType}">
                    <div class="gh-kanban-col-header">
                        <h3 class="gh-kanban-col-title">${formatInlineMarkdown(header)}</h3>
                        <span class="gh-kanban-count">${cards.length}</span>
                    </div>
                    <div class="gh-kanban-cards">${cardsHtml}</div>
                </div>`;
        }).join('');

        return `<div class="gh-kanban-board" style="--kanban-cols: ${headers.length};">${columnsHtml}</div>`;
    }

    const theadHtml = headers
        .map((h, idx) => `<th scope="col" style="text-align: ${alignments[idx] || 'left'};">${formatInlineMarkdown(h)}</th>`)
        .join('');

    const tbodyHtml = rows.map(row => {
        const cellsHtml = headers.map((_, idx) => {
            const cell = (row[idx] || '').trim();
            const align = alignments[idx] || 'left';
            const emptyClass = cell ? '' : ' class="is-empty"';
            return `<td${emptyClass} style="text-align: ${align};">${cell ? formatInlineMarkdown(cell) : ''}</td>`;
        }).join('');
        return `<tr>${cellsHtml}</tr>`;
    }).join('');

    return `
        <div class="gh-table-wrap" tabindex="0" role="region" aria-label="Roadmap table">
            <table class="gh-table">
                <thead><tr>${theadHtml}</tr></thead>
                <tbody>${tbodyHtml}</tbody>
            </table>
        </div>`;
}

function renderGitHubMarkdown(md) {
    const lines = md.replace(/\r\n/g, '\n').split('\n');
    let html = '';
    let inList = false;

    for (let i = 0; i < lines.length; i++) {
        const line = lines[i].trim();

        if (!line) {
            if (inList) {
                html += '</ul>';
                inList = false;
            }
            continue;
        }

        if (line.includes('|') && i + 1 < lines.length && isTableSeparator(lines[i + 1])) {
            if (inList) {
                html += '</ul>';
                inList = false;
            }
            const headers = splitTableRow(line);
            const alignments = getColumnAlignments(lines[i + 1]);
            const rows = [];
            i += 2;
            while (i < lines.length && lines[i].trim() && lines[i].includes('|')) {
                rows.push(splitTableRow(lines[i]));
                i++;
            }
            i--;
            html += renderMarkdownTable(headers, alignments, rows);
            continue;
        }

        if (/^---+$/.test(line)) {
            if (inList) {
                html += '</ul>';
                inList = false;
            }
            html += '<hr class="gh-hr">';
            continue;
        }

        const headingMatch = line.match(/^(#{1,4})\s+(.*)$/);
        if (headingMatch) {
            if (inList) {
                html += '</ul>';
                inList = false;
            }
            const level = Math.max(2, headingMatch[1].length);
            const content = formatInlineMarkdown(headingMatch[2]);
            html += `<h${level} class="gh-h${level}">${content}</h${level}>`;
            continue;
        }

        const taskMatch = line.match(/^-\s+\[([ xX])]\s+(.*)$/);
        if (taskMatch) {
            if (!inList) {
                html += '<ul class="gh-task-list">';
                inList = true;
            }
            const checked = taskMatch[1].toLowerCase() === 'x';
            const itemText = formatInlineMarkdown(taskMatch[2]);
            html += `
                <li class="gh-task-item ${checked ? 'is-completed' : 'is-pending'}">
                    <input type="checkbox" class="gh-checkbox" disabled ${checked ? 'checked' : ''}>
                    <span class="gh-task-label">${itemText}</span>
                </li>`;
            continue;
        }

        const bulletMatch = line.match(/^-\s+(.*)$/);
        if (bulletMatch) {
            if (!inList) {
                html += '<ul class="gh-list">';
                inList = true;
            }
            html += `<li>${formatInlineMarkdown(bulletMatch[1])}</li>`;
            continue;
        }

        if (inList) {
            html += '</ul>';
            inList = false;
        }
        html += `<p>${formatInlineMarkdown(line)}</p>`;
    }

    if (inList) {
        html += '</ul>';
    }

    return html;
}

async function loadRoadmap() {
    const container = document.getElementById('roadmap-content');
    const status = document.getElementById('roadmap-status');
    const sources = [
        'https://raw.githubusercontent.com/SebasMata/valhalla-echoes/master/ROADMAP.md',
        '../ROADMAP.md'
    ];

    status.hidden = false;
    status.textContent = 'Loading ROADMAP.md from the repository...';

    for (const url of sources) {
        const controller = new AbortController();
        const timeout = setTimeout(() => controller.abort(), 6000);

        try {
            const response = await fetch(url, { cache: 'no-store', signal: controller.signal });
            if (!response.ok) continue;

            const markdown = await response.text();
            const title = /^\s*# [^\r\n]+(?:\r?\n|$)/;
            if (!title.test(markdown)) continue;

            container.innerHTML = renderGitHubMarkdown(markdown.replace(title, ''));
            container.hidden = false;
            status.hidden = true;
            return;
        } catch (_) {
            // Continue to the next source if the request fails or times out.
        } finally {
            clearTimeout(timeout);
        }
    }

    status.textContent = 'The roadmap preview is unavailable. Open ROADMAP.md on GitHub to see the latest plans.';
}

loadRoadmap();
