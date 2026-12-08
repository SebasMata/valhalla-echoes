(() => {
    const tabList = document.getElementById('wiki-tabs');
    const tabs = [...tabList.querySelectorAll('a')];
    const panels = tabs.map(tab => document.getElementById(tab.hash.slice(1)));

    tabList.setAttribute('role', 'tablist');
    tabs.forEach((tab, index) => {
        tab.setAttribute('role', 'tab');
        tab.setAttribute('aria-controls', panels[index].id);
        panels[index].setAttribute('role', 'tabpanel');
        panels[index].tabIndex = 0;
    });

    function selectTab(selected) {
        tabs.forEach((tab, index) => {
            const active = index === selected;
            tab.setAttribute('aria-selected', String(active));
            tab.tabIndex = active ? 0 : -1;
            panels[index].hidden = !active;
        });
    }

    function selectFromHash() {
        const index = tabs.findIndex(tab => tab.hash === window.location.hash);
        selectTab(index === -1 ? 0 : index);
    }

    function activateTab(index) {
        const { hash } = tabs[index];
        if (window.location.hash !== hash) {
            window.history.pushState(null, '', hash);
        }
        selectTab(index);
    }

    tabs.forEach((tab, index) => {
        tab.addEventListener('click', event => {
            if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
            event.preventDefault();
            activateTab(index);
        });

        tab.addEventListener('keydown', event => {
            let next = index;
            switch (event.key) {
                case 'ArrowLeft':
                    next = (index - 1 + tabs.length) % tabs.length;
                    break;
                case 'ArrowRight':
                    next = (index + 1) % tabs.length;
                    break;
                case 'Home':
                    next = 0;
                    break;
                case 'End':
                    next = tabs.length - 1;
                    break;
                case ' ':
                    break;
                default:
                    return;
            }

            event.preventDefault();
            activateTab(next);
            tabs[next].focus();
        });
    });

    selectFromHash();
    window.addEventListener('hashchange', selectFromHash);
})();
