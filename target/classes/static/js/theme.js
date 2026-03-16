(function () {
    const STORAGE_KEY = 'ali-bank-theme';

    function applyTheme(theme) {
        document.body.setAttribute('data-theme', theme);
        const button = document.getElementById('themeToggle');
        if (button) {
            button.textContent = theme === 'dark' ? '☀️ Light' : '🌙 Dark';
        }
    }

    function getInitialTheme() {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (saved === 'light' || saved === 'dark') {
            return saved;
        }
        return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    }

    document.addEventListener('DOMContentLoaded', () => {
        const initial = getInitialTheme();
        applyTheme(initial);

        const button = document.getElementById('themeToggle');
        if (!button) {
            return;
        }

        button.addEventListener('click', () => {
            const current = document.body.getAttribute('data-theme') || 'light';
            const next = current === 'dark' ? 'light' : 'dark';
            localStorage.setItem(STORAGE_KEY, next);
            applyTheme(next);
        });
    });
})();
