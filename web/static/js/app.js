/**
 * BUS CROWD PREDICTOR - Presentation & Browser Helper Scripts
 * Minimal vanilla JS for UI transitions, theme toggling, and dynamic stop population.
 */

document.addEventListener('DOMContentLoaded', () => {
    // 1. Theme Toggle (Light / Dark)
    initThemeToggle();

    // 2. Dynamic Route Stops Synchronization
    initRouteSelectorSync();

    // 3. Dial Gauge Animation
    initDialGaugeAnimation();
});

function initThemeToggle() {
    const toggleBtn = document.getElementById('themeToggleBtn');
    if (!toggleBtn) return;

    const savedTheme = localStorage.getItem('buspredict_theme') || 'light';
    applyTheme(savedTheme);

    toggleBtn.addEventListener('click', () => {
        const currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
        const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
        applyTheme(newTheme);
        localStorage.setItem('buspredict_theme', newTheme);
    });
}

function applyTheme(theme) {
    if (theme === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
        const icon = document.getElementById('themeIcon');
        if (icon) icon.textContent = '☀️';
    } else {
        document.documentElement.removeAttribute('data-theme');
        const icon = document.getElementById('themeIcon');
        if (icon) icon.textContent = '🌙';
    }
}

function initRouteSelectorSync() {
    const routeSelect = document.getElementById('routeSelect');
    const originSelect = document.getElementById('originSelect');
    const destinationSelect = document.getElementById('destinationSelect');

    if (!routeSelect || !originSelect) return;

    routeSelect.addEventListener('change', async (e) => {
        const routeId = e.target.value;
        if (!routeId) return;

        try {
            const response = await fetch(`/api/routes/${routeId}/stops`);
            if (response.ok) {
                const stops = await response.json();
                
                // Clear and repopulate origin and destination dropdowns if they exist
                populateSelect(originSelect, stops, 'Select Boarding Stop');
                if (destinationSelect) {
                    populateSelect(destinationSelect, stops, 'Select Destination Stop');
                }
            }
        } catch (err) {
            console.log('Stops sync notice: utilizing static options');
        }
    });
}

function populateSelect(selectElement, stops, defaultLabel) {
    if (!selectElement) return;
    selectElement.innerHTML = `<option value="">${defaultLabel}</option>`;
    stops.forEach(stop => {
        const opt = document.createElement('option');
        opt.value = stop.stopName;
        opt.textContent = `${stop.stopSequence}. ${stop.stopName}`;
        selectElement.appendChild(opt);
    });
}

function initDialGaugeAnimation() {
    const gauge = document.querySelector('.dial-circle-progress');
    if (!gauge) return;

    const occupancy = parseFloat(gauge.getAttribute('data-occupancy') || '0');
    const circumference = 2 * Math.PI * 70; // r = 70
    const offset = circumference - (occupancy / 100) * circumference;

    gauge.style.strokeDasharray = `${circumference}`;
    gauge.style.strokeDashoffset = `${circumference}`;

    setTimeout(() => {
        gauge.style.strokeDashoffset = `${offset}`;
    }, 250);
}
