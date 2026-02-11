import { html, render } from 'lit';

export const showToast = (message, type = 'success') => {
    const container = document.getElementById('toast-container');
    const colorClass = type === 'success' ? 'bg-green-500' : 'bg-red-500';

    const template = html`
        <div class="${colorClass} text-white px-6 py-3 rounded shadow-lg mb-2 transition-opacity duration-500 animate-bounce">
            ${message}
        </div>
    `;

    render(template, container);

    // Hilang otomatis setelah 3 detik
    setTimeout(() => render(html``, container), 3000);
};

// Listen ke event dari HTMX jika server mengirim header HX-Trigger
document.addEventListener('show-toast', (e) => {
    showToast(e.detail.value, e.detail.type);
});