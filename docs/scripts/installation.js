document.querySelectorAll('#installation .copy-btn').forEach(button => {
    const feedback = button.closest('.step-body').querySelector('.copy-feedback');

    button.addEventListener('click', async () => {
        feedback.textContent = '';

        try {
            await navigator.clipboard.writeText(button.dataset.copy);
            feedback.textContent = 'Copied to clipboard.';
        } catch (_) {
            feedback.textContent = 'Copy unavailable. Select and copy the text above.';
        }
    });
});
