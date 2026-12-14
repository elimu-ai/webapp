// Dark theme for Chart.js charts (see also static/css/dark.css).
// Include this after Chart.js, and before any chart is created.
if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
    Chart.defaults.color = 'rgba(255,255,255, 0.7)'; // labels and legends
    Chart.defaults.borderColor = 'rgba(255,255,255, 0.15)'; // grid lines
    Chart.defaults.scales.radialLinear.ticks.backdropColor = 'transparent';
}
