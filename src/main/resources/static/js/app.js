(function () {
    'use strict';

    // Dark / light theme (the saved choice is applied in <head> before the page is painted)
    document.querySelectorAll('#theme-toggle').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            try { localStorage.setItem('sz-theme', next); } catch (e) { /* storage may be blocked */ }
        });
    });

    // Language switch: add ?lang=xx to the current address and keep the other parameters
    document.querySelectorAll('[data-lang]').forEach(function (link) {
        link.addEventListener('click', function (event) {
            event.preventDefault();
            var url = new URL(window.location.href);
            url.searchParams.set('lang', link.getAttribute('data-lang'));
            window.location.href = url.toString();
        });
    });

    // Sale countdown on the Deals page
    var box = document.getElementById('countdown');
    if (box) {
        var end = new Date(box.getAttribute('data-end')).getTime();
        var pad = function (n) { return String(n).padStart(2, '0'); };
        var tick = function () {
            var left = Math.max(0, end - Date.now());
            var minutes = Math.floor(left / 60000);
            document.getElementById('cd-d').textContent = pad(Math.floor(minutes / 1440));
            document.getElementById('cd-h').textContent = pad(Math.floor((minutes % 1440) / 60));
            document.getElementById('cd-m').textContent = pad(minutes % 60);
        };
        tick();
        setInterval(tick, 30000);
    }

    // Checkout: show card fields only for "card", format number and expiry while typing
    var cardBox = document.getElementById('card-fields');
    if (cardBox) {
        var radios = document.querySelectorAll('input[name="paymentMethod"]');
        var toggle = function () {
            var selected = document.querySelector('input[name="paymentMethod"]:checked');
            var isCard = !selected || selected.value === 'CARD';
            cardBox.hidden = !isCard;
            cardBox.querySelectorAll('input').forEach(function (i) { i.required = isCard; });
        };
        radios.forEach(function (r) { r.addEventListener('change', toggle); });
        toggle();

        var number = cardBox.querySelector('[name="cardNumber"]');
        number.addEventListener('input', function () {
            var digits = number.value.replace(/\D/g, '').slice(0, 16);
            number.value = digits.replace(/(.{4})/g, '$1 ').trim();
        });
        var expiry = cardBox.querySelector('[name="cardExpiry"]');
        expiry.addEventListener('input', function () {
            var digits = expiry.value.replace(/\D/g, '').slice(0, 4);
            expiry.value = digits.length > 2 ? digits.slice(0, 2) + '/' + digits.slice(2) : digits;
        });
    }
})();

// Checkout: a click on a saved address fills the city and street fields
document.querySelectorAll('.saved-addresses .chip').forEach(function (chip) {
    chip.addEventListener('click', function () {
        var form = chip.closest('form');
        form.querySelector('[name="city"]').value = chip.getAttribute('data-city');
        form.querySelector('[name="street"]').value = chip.getAttribute('data-street');
        document.querySelectorAll('.saved-addresses .chip').forEach(function (c) { c.classList.remove('active'); });
        chip.classList.add('active');
    });
});

// Admin: confirm before deleting
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
        if (!window.confirm(form.getAttribute('data-confirm'))) event.preventDefault();
    });
});

// Admin product form: preview of the chosen photo
var photoInput = document.getElementById('photo');
if (photoInput) {
    photoInput.addEventListener('change', function () {
        var file = photoInput.files[0];
        var img = document.getElementById('photo-preview');
        if (file && img) { img.src = URL.createObjectURL(file); }
    });
}

// "Товар дня": countdown to the end of the day
(function () {
    var box = document.querySelector('[data-countdown]');
    if (!box) return;
    var h = box.querySelector('[data-h]'), m = box.querySelector('[data-m]'), s = box.querySelector('[data-s]');
    function pad(n) { return (n < 10 ? '0' : '') + n; }
    function tick() {
        var now = new Date(), end = new Date(now);
        end.setHours(24, 0, 0, 0);
        var left = Math.max(0, Math.floor((end - now) / 1000));
        h.textContent = pad(Math.floor(left / 3600));
        m.textContent = pad(Math.floor(left % 3600 / 60));
        s.textContent = pad(left % 60);
    }
    tick();
    setInterval(tick, 1000);
})();
