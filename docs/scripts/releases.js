(() => {
    'use strict';

    const CONFIG = {
        modrinthSlug: 'valhalla-echoes',
        githubRepo: 'sebasmata/valhalla-echoes',
        cacheKey: 'valhalla_echoes_releases_cache_v1',
        cacheTtlMs: 15 * 60 * 1000, // 15 minutes
        fetchTimeoutMs: 8000,
        modrinthProjectUrl: 'https://api.modrinth.com/v2/project/valhalla-echoes',
        modrinthVersionsUrl: 'https://api.modrinth.com/v2/project/valhalla-echoes/version',
        githubReleasesUrl: 'https://api.github.com/repos/sebasmata/valhalla-echoes/releases',
        modrinthWebBase: 'https://modrinth.com/mod/valhalla-echoes'
    };

    const EXCLUDED_JAR_PATTERN = /(?:-(?:sources|javadoc|dev|api))\.jar$/i;

    const STATIC_FALLBACK_RELEASES = [
        {
            id: '0.7.2',
            source: 'github',
            version: '0.7.2',
            name: 'Valhalla Echoes 0.7.2',
            channel: 'RELEASE',
            mcVersions: ['26.3'],
            mcDisplay: '26.3',
            loader: 'Fabric 0.20.1+',
            java: 'Java 25+',
            javaShort: '25+',
            dateIso: '2026-12-08T00:00:00Z',
            dateFormatted: 'Dec 8, 2026',
            fileName: 'valhalla-echoes-0.7.2.jar',
            fileSize: 0,
            fileSizeFormatted: '',
            downloadUrl: 'https://github.com/sebasmata/valhalla-echoes/releases/download/v0.7.2/valhalla-echoes-0.7.2.jar',
            modrinthUrl: 'https://modrinth.com/mod/valhalla-echoes/versions',
            pageUrl: 'https://github.com/sebasmata/valhalla-echoes/releases/tag/v0.7.2',
            downloads: 0,
            notes: 'Maintenance & visual polish update reworking 27 textures in modern vanilla pixel-art style: all 5 Nordic foods, 5 clan mead bottles, 6 Wooden Tankard variants, all 4 Viking Barrel faces, Draugr Ash, the Draugr Spawn Egg, and all 5 status effect HUD icons.',
            summary: 'Visual & icon rework of 27 textures covering Nordic foods, mead bottles, Wooden Tankards, Viking Barrel faces, Draugr Ash, Draugr Spawn Egg, and status effect icons.'
        },
        {
            id: '0.7.1',
            source: 'github',
            version: '0.7.1',
            name: 'Valhalla Echoes 0.7.1',
            channel: 'RELEASE',
            mcVersions: ['26.3'],
            mcDisplay: '26.3',
            loader: 'Fabric 0.20.1+',
            java: 'Java 25+',
            javaShort: '25+',
            dateIso: '2026-12-06T00:00:00Z',
            dateFormatted: 'Dec 6, 2026',
            fileName: 'valhalla-echoes-0.7.1.jar',
            fileSize: 0,
            fileSizeFormatted: '',
            downloadUrl: 'https://github.com/sebasmata/valhalla-echoes/releases/download/v0.7.1/valhalla-echoes-0.7.1.jar',
            modrinthUrl: 'https://modrinth.com/mod/valhalla-echoes/versions',
            pageUrl: 'https://github.com/sebasmata/valhalla-echoes/releases/tag/v0.7.1',
            downloads: 0,
            notes: 'Systems & Items update adding 5 custom status effects, Draugr Ash, 4 Nordic brewable potions, 5 Nordic foods, 5 meads in bottles and stackable Wooden Tankards, the Viking Barrel block, clan mead offerings, and full 11-language localization.',
            summary: 'Systems & Items update adding Nordic foods, 4 brewable potions, 5 custom effects, 5 clan meads, Wooden Tankards, and the Viking Barrel.'
        }
    ];

    function getQueryFlags() {
        try {
            const params = new URLSearchParams(window.location.search);
            return {
                forceFallback: params.has('fallback') || params.has('offline'),
                forceRefresh: params.has('refresh')
            };
        } catch (_) {
            return { forceFallback: false, forceRefresh: false };
        }
    }

    function escapeHtml(str) {
        return String(str == null ? '' : str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function stripLeadingV(version) {
        return String(version || '').trim().replace(/^v(?=\d)/i, '');
    }

    function formatFileSize(bytes) {
        const num = Number(bytes);
        if (!Number.isFinite(num) || num <= 0) return '';
        if (num >= 1024 * 1024) {
            return `${(num / (1024 * 1024)).toFixed(2)} MB`;
        }
        return `${Math.round(num / 1024)} KB`;
    }

    function formatDate(isoString) {
        if (!isoString) return '';
        const parsed = new Date(isoString);
        if (Number.isNaN(parsed.getTime())) return '';
        return parsed.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    }

    function formatNumber(num) {
        const n = Number(num);
        if (!Number.isFinite(n) || n < 0) return '';
        return n.toLocaleString('en-US');
    }

    function inferRequirements(mcVersions, versionStr) {
        const primaryMc = (Array.isArray(mcVersions) && mcVersions.length > 0)
            ? mcVersions[mcVersions.length - 1]
            : '';

        if (/^26\./.test(primaryMc) || /^2[6-9]\./.test(primaryMc)) {
            return {
                loader: 'Fabric 0.20.1+',
                java: 'Java 25+',
                javaShort: '25+',
                fabricApi: '>=0.166.2+26.3'
            };
        }
        if (/^1\.21\./.test(primaryMc)) {
            return {
                loader: 'Fabric 0.18.4+',
                java: 'Java 21+',
                javaShort: '21+',
                fabricApi: '1.21.11'
            };
        }

        // Fallback inference from mod version when MC version isn't explicit
        const clean = stripLeadingV(versionStr);
        const parts = clean.split('.').map(p => parseInt(p, 10));
        if (!Number.isNaN(parts[0]) && !Number.isNaN(parts[1]) && (parts[0] > 0 || parts[1] >= 5)) {
            return {
                loader: 'Fabric 0.20.1+',
                java: 'Java 25+',
                javaShort: '25+',
                fabricApi: '>=0.166.2+26.3'
            };
        }
        return {
            loader: 'Fabric 0.18.4+',
            java: 'Java 21+',
            javaShort: '21+',
            fabricApi: '1.21.11'
        };
    }

    function inferChannel(versionType, versionStr, isPrerelease) {
        const lowerVer = String(versionStr || '').toLowerCase();
        if (lowerVer.includes('pre-alpha')) return 'PRE-ALPHA';
        if (lowerVer.includes('alpha')) return 'ALPHA';
        if (lowerVer.includes('beta')) return 'BETA';
        if (lowerVer.includes('rc')) return 'RC';
        if (versionType) {
            const norm = String(versionType).toUpperCase();
            if (norm === 'RELEASE' || norm === 'BETA' || norm === 'ALPHA') return norm;
        }
        return isPrerelease ? 'BETA' : 'RELEASE';
    }

    function inferMcFromText(text, versionStr) {
        const haystack = String(text || '');
        const match26 = haystack.match(/\b(26\.\d+(?:\.\d+)?)\b/);
        if (match26) return [match26[1]];
        const match121 = haystack.match(/\b(1\.21(?:\.\d+)?)\b/);
        if (match121) return [match121[1]];

        const clean = stripLeadingV(versionStr);
        const parts = clean.split('.').map(p => parseInt(p, 10));
        if (!Number.isNaN(parts[0]) && !Number.isNaN(parts[1]) && (parts[0] > 0 || parts[1] >= 5)) {
            return ['26.3'];
        }
        return ['1.21.11'];
    }

    function extractPlainSummary(markdown, fallbackTitle) {
        if (!markdown) return fallbackTitle || 'Release package available for download.';
        const lines = String(markdown).replace(/\r\n/g, '\n').split('\n');
        for (const rawLine of lines) {
            let line = rawLine.trim();
            if (!line) continue;
            if (/^#{1,6}\s+/.test(line)) continue;
            if (/^---+$/.test(line)) continue;
            if (/^\*\*Minecraft:|\*\*Full Changelog/i.test(line)) continue;
            line = line
                .replace(/^[-*+]\s+/, '')
                .replace(/\[([^\]]+)]\([^)]+\)/g, '$1')
                .replace(/`([^`]+)`/g, '$1')
                .replace(/\*\*([^*]+)\*\*/g, '$1')
                .replace(/\*([^*]+)\*/g, '$1')
                .replace(/\s+/g, ' ')
                .trim();
            if (line.length >= 12) {
                return line.length > 130 ? `${line.slice(0, 127).trimEnd()}...` : line;
            }
        }
        return fallbackTitle || 'Release package available for download.';
    }

    function formatInlineNotes(text) {
        return escapeHtml(text)
            .replace(/`([^`]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
            .replace(/(^|[^*])\*([^*]+)\*(?!\*)/g, '$1<em>$2</em>');
    }

    function renderNotesHtml(markdown, fallbackSummary) {
        const source = (markdown && markdown.trim()) ? markdown : fallbackSummary;
        if (!source) {
            return '<p>No changelog notes available for this build.</p>';
        }

        const lines = String(source).replace(/\r\n/g, '\n').split('\n');
        let html = '';
        let inList = false;

        for (const rawLine of lines) {
            const line = rawLine.trim();
            if (!line) {
                if (inList) {
                    html += '</ul>';
                    inList = false;
                }
                continue;
            }

            if (/^---+$/.test(line)) {
                if (inList) {
                    html += '</ul>';
                    inList = false;
                }
                continue;
            }

            const headingMatch = line.match(/^#{1,4}\s+(.*)$/);
            if (headingMatch) {
                if (inList) {
                    html += '</ul>';
                    inList = false;
                }
                html += `<h4 class="notes-heading">${formatInlineNotes(headingMatch[1])}</h4>`;
                continue;
            }

            const listMatch = line.match(/^[-*+]\s+(.*)$/);
            if (listMatch) {
                if (!inList) {
                    html += '<ul class="notes-list">';
                    inList = true;
                }
                html += `<li>${formatInlineNotes(listMatch[1])}</li>`;
                continue;
            }

            if (inList) {
                html += '</ul>';
                inList = false;
            }
            html += `<p>${formatInlineNotes(line)}</p>`;
        }

        if (inList) {
            html += '</ul>';
        }
        return html;
    }

    function pickPrimaryModrinthFile(files) {
        if (!Array.isArray(files) || files.length === 0) return null;
        const jarFiles = files.filter(f =>
            f && typeof f.filename === 'string' &&
            f.filename.toLowerCase().endsWith('.jar') &&
            !EXCLUDED_JAR_PATTERN.test(f.filename)
        );
        const candidates = jarFiles.length > 0 ? jarFiles : files;
        return candidates.find(f => f.primary) || candidates[0] || null;
    }

    function pickPrimaryGitHubAsset(assets) {
        if (!Array.isArray(assets) || assets.length === 0) return null;
        const playable = assets.filter(a =>
            a && typeof a.name === 'string' &&
            a.name.toLowerCase().endsWith('.jar') &&
            !EXCLUDED_JAR_PATTERN.test(a.name)
        );
        return playable[0] || null;
    }

    function normalizeModrinthVersion(v) {
        const file = pickPrimaryModrinthFile(v.files);
        if (!file || !file.url) return null;

        const cleanVersion = stripLeadingV(v.version_number || v.name);
        const mcVersions = Array.isArray(v.game_versions) && v.game_versions.length > 0
            ? v.game_versions
            : inferMcFromText(v.name || v.changelog, cleanVersion);
        const reqs = inferRequirements(mcVersions, cleanVersion);
        const channel = inferChannel(v.version_type, cleanVersion, v.version_type !== 'release');
        const modrinthUrl = `${CONFIG.modrinthWebBase}/version/${encodeURIComponent(v.id)}`;

        return {
            id: String(v.id),
            source: 'modrinth',
            version: cleanVersion,
            name: v.name || `Valhalla Echoes ${cleanVersion}`,
            channel,
            mcVersions,
            mcDisplay: mcVersions.join(', '),
            loader: reqs.loader,
            java: reqs.java,
            javaShort: reqs.javaShort,
            dateIso: v.date_published || '',
            dateFormatted: formatDate(v.date_published),
            fileName: file.filename,
            fileSize: Number(file.size) || 0,
            fileSizeFormatted: formatFileSize(file.size),
            downloadUrl: file.url,
            modrinthUrl,
            pageUrl: modrinthUrl,
            downloads: Number(v.downloads) || 0,
            notes: v.changelog || '',
            summary: extractPlainSummary(v.changelog, v.name)
        };
    }

    function normalizeGitHubRelease(r) {
        if (!r || r.draft) return null;
        const asset = pickPrimaryGitHubAsset(r.assets);
        if (!asset || !asset.browser_download_url) return null;

        const cleanVersion = stripLeadingV(r.tag_name || r.name);
        const mcVersions = inferMcFromText(`${r.name || ''}\n${r.body || ''}`, cleanVersion);
        const reqs = inferRequirements(mcVersions, cleanVersion);
        const channel = inferChannel(null, cleanVersion, Boolean(r.prerelease));

        return {
            id: String(r.tag_name || r.id),
            source: 'github',
            version: cleanVersion,
            name: r.name || `Valhalla Echoes ${cleanVersion}`,
            channel,
            mcVersions,
            mcDisplay: mcVersions.join(', '),
            loader: reqs.loader,
            java: reqs.java,
            javaShort: reqs.javaShort,
            dateIso: r.published_at || r.created_at || '',
            dateFormatted: formatDate(r.published_at || r.created_at),
            fileName: asset.name,
            fileSize: Number(asset.size) || 0,
            fileSizeFormatted: formatFileSize(asset.size),
            downloadUrl: asset.browser_download_url,
            modrinthUrl: `${CONFIG.modrinthWebBase}/versions`,
            pageUrl: r.html_url || `https://github.com/${CONFIG.githubRepo}/releases`,
            downloads: Number(asset.download_count) || 0,
            notes: r.body || '',
            summary: extractPlainSummary(r.body, r.name)
        };
    }

    async function fetchJsonWithTimeout(url) {
        const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
        const timer = controller ? setTimeout(() => controller.abort(), CONFIG.fetchTimeoutMs) : null;
        try {
            const response = await fetch(url, {
                signal: controller ? controller.signal : undefined
            });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status} for ${url}`);
            }
            return await response.json();
        } finally {
            if (timer) clearTimeout(timer);
        }
    }

    function readCache() {
        try {
            const raw = window.localStorage.getItem(CONFIG.cacheKey);
            if (!raw) return null;
            const parsed = JSON.parse(raw);
            if (!parsed || !Array.isArray(parsed.releases) || parsed.releases.length === 0) return null;
            if (Date.now() - Number(parsed.cachedAt) > CONFIG.cacheTtlMs) return null;
            return parsed;
        } catch (_) {
            return null;
        }
    }

    function writeCache(payload) {
        try {
            window.localStorage.setItem(CONFIG.cacheKey, JSON.stringify({
                ...payload,
                cachedAt: Date.now()
            }));
        } catch (_) {
            // Ignore quota or private-browsing storage errors
        }
    }

    async function loadFromModrinth() {
        const [projectRes, versionsRes] = await Promise.allSettled([
            fetchJsonWithTimeout(CONFIG.modrinthProjectUrl),
            fetchJsonWithTimeout(CONFIG.modrinthVersionsUrl)
        ]);

        if (versionsRes.status !== 'fulfilled' || !Array.isArray(versionsRes.value)) {
            throw new Error('Modrinth versions API unavailable');
        }

        const releases = versionsRes.value
            .filter(v => !Array.isArray(v.loaders) || v.loaders.length === 0 || v.loaders.includes('fabric'))
            .map(normalizeModrinthVersion)
            .filter(Boolean)
            .sort((a, b) => new Date(b.dateIso).getTime() - new Date(a.dateIso).getTime());

        if (releases.length === 0) {
            throw new Error('No playable Fabric versions found on Modrinth');
        }

        const project = (projectRes.status === 'fulfilled' && projectRes.value)
            ? {
                downloads: Number(projectRes.value.downloads) || 0,
                followers: Number(projectRes.value.followers) || 0,
                updated: projectRes.value.updated || ''
            }
            : null;

        return {
            source: 'modrinth',
            project,
            releases
        };
    }

    async function loadFromGitHub() {
        const rawReleases = await fetchJsonWithTimeout(CONFIG.githubReleasesUrl);
        if (!Array.isArray(rawReleases)) {
            throw new Error('GitHub releases API unavailable');
        }

        const releases = rawReleases
            .map(normalizeGitHubRelease)
            .filter(Boolean)
            .sort((a, b) => new Date(b.dateIso).getTime() - new Date(a.dateIso).getTime());

        if (releases.length === 0) {
            throw new Error('No playable releases found on GitHub');
        }

        return {
            source: 'github',
            project: null,
            releases
        };
    }

    async function fetchReleaseBundle(flags) {
        if (flags.forceFallback) return null;

        if (!flags.forceRefresh) {
            const cached = readCache();
            if (cached) return cached;
        }

        try {
            const modrinthData = await loadFromModrinth();
            writeCache(modrinthData);
            return modrinthData;
        } catch (_) {
            // Fall through to GitHub Releases API
        }

        try {
            const githubData = await loadFromGitHub();
            writeCache(githubData);
            return githubData;
        } catch (_) {
            return null;
        }
    }

    function applyGlobalBindings(bundle) {
        const latest = bundle.releases[0];
        if (!latest) return;

        document.querySelectorAll('[data-release-version]').forEach(el => {
            el.textContent = latest.version;
        });

        document.querySelectorAll('[data-release-mc]').forEach(el => {
            el.textContent = latest.mcDisplay;
        });

        document.querySelectorAll('[data-release-loader]').forEach(el => {
            el.textContent = latest.loader;
        });

        document.querySelectorAll('[data-release-java]').forEach(el => {
            el.textContent = latest.java;
        });

        document.querySelectorAll('[data-release-filename]').forEach(el => {
            el.textContent = latest.fileName;
        });

        document.querySelectorAll('[data-release-copy-filename]').forEach(el => {
            el.setAttribute('data-copy', latest.fileName);
        });

        document.querySelectorAll('[data-release-date]').forEach(el => {
            if (latest.dateFormatted) el.textContent = latest.dateFormatted;
        });

        document.querySelectorAll('[data-release-size]').forEach(el => {
            if (latest.fileSizeFormatted) el.textContent = latest.fileSizeFormatted;
        });

        document.querySelectorAll('[data-release-download-link]').forEach(el => {
            el.setAttribute('href', latest.downloadUrl);
        });

        document.querySelectorAll('[data-release-modrinth-link]').forEach(el => {
            el.setAttribute('href', latest.source === 'modrinth' ? latest.modrinthUrl : latest.pageUrl);
        });

        document.querySelectorAll('[data-release-source]').forEach(el => {
            el.textContent = bundle.source === 'modrinth' ? 'MODRINTH LIVE' : 'GITHUB RELEASES';
        });

        if (bundle.project && bundle.project.downloads > 0) {
            const formattedDownloads = formatNumber(bundle.project.downloads);
            document.querySelectorAll('[data-project-downloads]').forEach(el => {
                el.textContent = formattedDownloads;
            });
            document.querySelectorAll('[data-project-downloads-plate]').forEach(el => {
                el.hidden = false;
            });
        }
    }

    function readStaticOptionsFromSelect(selectEl) {
        const domReleases = Array.from(selectEl.options).map((opt, idx) => {
            const version = stripLeadingV(opt.value);
            const mc = opt.getAttribute('data-mc') || '26.3';
            const loader = opt.getAttribute('data-loader') || 'Fabric 0.20.1+';
            const java = opt.getAttribute('data-java') || 'Java 25+';
            const channel = opt.getAttribute('data-channel') || 'BETA';
            const fileName = opt.getAttribute('data-filename') || `valhalla-echoes-${version}.jar`;
            const downloadUrl = opt.getAttribute('data-download-url') ||
                `https://github.com/${CONFIG.githubRepo}/releases/download/v${version}/${fileName}`;
            const modrinthUrl = opt.getAttribute('data-modrinth-url') || `${CONFIG.modrinthWebBase}/versions`;
            const dateFormatted = opt.getAttribute('data-date') || '';
            const fileSizeFormatted = opt.getAttribute('data-size') || '';
            const notes = opt.getAttribute('data-notes') || '';

            return {
                id: opt.getAttribute('data-id') || version,
                source: modrinthUrl.includes('/version/') ? 'modrinth' : 'github',
                version,
                name: `Valhalla Echoes ${version}`,
                channel,
                mcVersions: [mc],
                mcDisplay: mc,
                loader,
                java,
                javaShort: java.replace(/^Java\s*/i, ''),
                dateIso: '',
                dateFormatted,
                fileName,
                fileSize: 0,
                fileSizeFormatted,
                downloadUrl,
                modrinthUrl,
                pageUrl: modrinthUrl,
                notes,
                summary: notes,
                isLatest: idx === 0
            };
        });

        const existingVersions = new Set(domReleases.map(r => r.version));
        const missingFallbacks = STATIC_FALLBACK_RELEASES.filter(r => !existingVersions.has(r.version));
        return [...missingFallbacks, ...domReleases];
    }

    function bindDownloadPage(bundle) {
        const selectEl = document.querySelector('[data-release-select]');
        if (!selectEl) return;

        let releases = bundle ? bundle.releases : readStaticOptionsFromSelect(selectEl);

        if (bundle && bundle.releases.length > 0) {
            selectEl.innerHTML = '';
            bundle.releases.forEach((rel, idx) => {
                const option = document.createElement('option');
                option.value = rel.id;
                option.textContent = idx === 0
                    ? `${rel.version} — Minecraft ${rel.mcDisplay} (Latest)`
                    : `${rel.version} — Minecraft ${rel.mcDisplay}`;
                selectEl.appendChild(option);
            });
            renderReleaseMatrix(bundle.releases);
        }

        const downloadBtn = document.querySelector('[data-selected-download-link]');
        const downloadVer = document.querySelector('[data-selected-version]');
        const downloadSub = document.querySelector('[data-selected-download-sub]');
        const modrinthBtn = document.querySelector('[data-selected-modrinth-link]');
        const modrinthLabel = document.querySelector('[data-selected-modrinth-label]');
        const modrinthSub = document.querySelector('[data-selected-modrinth-sub]');
        const metaMc = document.querySelector('[data-selected-mc]');
        const metaLoader = document.querySelector('[data-selected-loader]');
        const metaPublished = document.querySelector('[data-selected-published]');
        const metaFile = document.querySelector('[data-selected-filename]');
        const metaChannel = document.querySelector('[data-selected-channel]');
        const notesTitle = document.querySelector('[data-selected-notes-title]');
        const notesBody = document.querySelector('[data-selected-notes-body]');

        function updateSelectedView() {
            const idx = Math.max(0, selectEl.selectedIndex);
            const rel = releases[idx];
            if (!rel) return;

            if (downloadBtn) downloadBtn.setAttribute('href', rel.downloadUrl);
            if (downloadVer) downloadVer.textContent = rel.version;
            if (downloadSub) {
                const parts = ['Direct .JAR'];
                if (rel.fileSizeFormatted) parts.push(rel.fileSizeFormatted);
                parts.push(rel.source === 'modrinth' ? 'Modrinth CDN' : 'GitHub Releases');
                downloadSub.textContent = parts.join(' • ');
            }

            if (modrinthBtn) {
                modrinthBtn.setAttribute('href', rel.source === 'modrinth' ? rel.modrinthUrl : rel.pageUrl);
            }
            if (modrinthLabel) {
                modrinthLabel.textContent = rel.source === 'modrinth' ? 'View on Modrinth' : 'View on GitHub';
            }
            if (modrinthSub) {
                modrinthSub.textContent = rel.source === 'modrinth'
                    ? 'Version Page & Changelog ↗'
                    : 'GitHub Release Notes ↗';
            }

            if (metaMc) metaMc.textContent = rel.mcDisplay;
            if (metaLoader) metaLoader.textContent = `${rel.loader} / ${rel.java}`;
            if (metaPublished) {
                const pubParts = [];
                if (rel.dateFormatted) pubParts.push(rel.dateFormatted);
                if (rel.fileSizeFormatted) pubParts.push(rel.fileSizeFormatted);
                metaPublished.textContent = pubParts.length > 0 ? pubParts.join(' • ') : 'Available';
            }
            if (metaFile) metaFile.textContent = rel.fileName;
            if (metaChannel) metaChannel.textContent = `CHANNEL: ${rel.channel}`;

            if (notesTitle) {
                notesTitle.textContent = `Release Notes — ${rel.version}`;
            }
            if (notesBody) {
                notesBody.innerHTML = renderNotesHtml(rel.notes, rel.summary);
            }
        }

        selectEl.onchange = updateSelectedView;
        updateSelectedView();
    }

    function renderReleaseMatrix(releases) {
        const tbody = document.querySelector('[data-release-list]');
        if (!tbody || !Array.isArray(releases) || releases.length === 0) return;

        const latestMc = releases[0].mcDisplay;
        tbody.innerHTML = releases.map((rel, idx) => {
            const isLatest = idx === 0;
            const statusText = isLatest
                ? 'LATEST'
                : (rel.mcDisplay === latestMc ? rel.channel : 'LEGACY');
            const statusClass = isLatest ? 'status-tag tag-latest' : 'status-tag';
            const rowClass = isLatest ? ' class="row-active"' : '';
            const metaLine = [rel.dateFormatted, rel.fileSizeFormatted].filter(Boolean).join(' • ');
            const pageLabel = rel.source === 'modrinth' ? 'Modrinth ↗' : 'GitHub ↗';
            const pageHref = rel.source === 'modrinth' ? rel.modrinthUrl : rel.pageUrl;

            return `<tr${rowClass}>
                <td>
                    <div class="matrix-ver-line">
                        <code>${escapeHtml(rel.version)}</code>
                        <span class="${statusClass}">${escapeHtml(statusText)}</span>
                    </div>
                    <div class="matrix-note">${escapeHtml(rel.summary)}</div>
                </td>
                <td>
                    <code>${escapeHtml(rel.mcDisplay)}</code>
                    <div class="matrix-sub">Java ${escapeHtml(rel.javaShort)}</div>
                </td>
                <td>
                    <span class="matrix-date">${escapeHtml(metaLine || '—')}</span>
                </td>
                <td>
                    <div class="matrix-actions">
                        <a href="${escapeHtml(rel.downloadUrl)}" class="matrix-link matrix-link-primary">Download .JAR</a>
                        <a href="${escapeHtml(pageHref)}" class="matrix-link" target="_blank" rel="noopener noreferrer">${pageLabel}</a>
                    </div>
                </td>
            </tr>`;
        }).join('');
    }

    async function init() {
        const flags = getQueryFlags();
        // Wire static select interactivity immediately so the page is usable before fetch finishes
        bindDownloadPage(null);

        const bundle = await fetchReleaseBundle(flags);
        if (!bundle || !Array.isArray(bundle.releases) || bundle.releases.length === 0) {
            return;
        }

        applyGlobalBindings(bundle);
        bindDownloadPage(bundle);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
