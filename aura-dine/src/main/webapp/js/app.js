/* Aura Dine: small vanilla-JS enhancements (no frameworks). */
document.addEventListener('DOMContentLoaded', function () {

    // 1. Image fallback: hide broken images so the gold dish-name tile shows instead.
    document.querySelectorAll('.dish-media img').forEach(function (img) {
        img.addEventListener('error', function () { img.style.display = 'none'; });
    });

    // 2. Menu category filter.
    var filterButtons = document.querySelectorAll('.filter-btn');
    var dishes = document.querySelectorAll('.dish-item');
    filterButtons.forEach(function (btn) {
        btn.addEventListener('click', function () {
            var filter = btn.getAttribute('data-filter');
            filterButtons.forEach(function (b) { b.classList.toggle('active', b === btn); });
            dishes.forEach(function (dish) {
                var show = filter === 'all' || dish.getAttribute('data-category') === filter;
                dish.style.display = show ? '' : 'none';
            });
        });
    });

    // 3. Confirm destructive table actions.
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!window.confirm(form.getAttribute('data-confirm'))) e.preventDefault();
        });
    });
});
