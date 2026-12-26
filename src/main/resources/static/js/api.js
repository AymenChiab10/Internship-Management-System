/**
 * Client HTTP centralise pour les appels REST (CSR) avec gestion CSRF et erreurs JSON.
 */
(function (window) {
    'use strict';

    function getMeta(name) {
        const el = document.querySelector('meta[name="' + name + '"]');
        return el ? el.getAttribute('content') : null;
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function isSafeHttpUrl(url) {
        if (!url) {
            return false;
        }
        return /^https?:\/\//i.test(String(url).trim());
    }

    function formatDate(isoDate) {
        if (!isoDate) {
            return '—';
        }
        const parts = String(isoDate).split('-');
        if (parts.length !== 3) {
            return escapeHtml(isoDate);
        }
        return parts[2] + '/' + parts[1] + '/' + parts[0];
    }

    function formatDateTime(isoDateTime) {
        if (!isoDateTime) {
            return '—';
        }
        const date = new Date(isoDateTime);
        if (Number.isNaN(date.getTime())) {
            return escapeHtml(isoDateTime);
        }
        return date.toLocaleString('fr-FR', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    function toDatetimeLocalValue(isoDateTime) {
        if (!isoDateTime) {
            return '';
        }
        return String(isoDateTime).slice(0, 16);
    }

    function showToast(message, type) {
        const variant = type || 'success';
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            container.style.zIndex = '1080';
            document.body.appendChild(container);
        }

        const bgClass = variant === 'danger' ? 'text-bg-danger'
            : variant === 'warning' ? 'text-bg-warning'
                : variant === 'info' ? 'text-bg-info'
                    : 'text-bg-success';

        const toastEl = document.createElement('div');
        toastEl.className = 'toast align-items-center border-0 ' + bgClass;
        toastEl.setAttribute('role', 'alert');
        toastEl.setAttribute('aria-live', 'assertive');
        toastEl.setAttribute('aria-atomic', 'true');
        toastEl.innerHTML =
            '<div class="d-flex">' +
            '<div class="toast-body">' + escapeHtml(message) + '</div>' +
            '<button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Fermer"></button>' +
            '</div>';

        container.appendChild(toastEl);
        if (window.bootstrap && window.bootstrap.Toast) {
            const toast = new window.bootstrap.Toast(toastEl, { delay: 4000 });
            toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
            toast.show();
        } else {
            toastEl.classList.add('show');
            setTimeout(() => toastEl.remove(), 4000);
        }
    }

    function buildBadge(status) {
        const labels = {
            PLANNED: ['Planifié', 'secondary'],
            IN_PROGRESS: ['En cours', 'primary'],
            COMPLETED: ['Terminé', 'success'],
            CANCELLED: ['Annulé', 'dark'],
            PENDING: ['En attente', 'secondary'],
            SUBMITTED: ['Soumis', 'info'],
            VALIDATED: ['Validé', 'success'],
            NEEDS_REVISION: ['À réviser', 'warning'],
            SCHEDULED: ['Planifiée', 'primary'],
            ONLINE: ['En ligne', 'info'],
            IN_PERSON: ['Présentiel', 'secondary'],
            OBSERVATION: ['Observation', 'secondary'],
            RECOMMENDATION: ['Recommandation', 'primary'],
            ALERT: ['Alerte', 'danger'],
            REPORT: ['Rapport', 'primary'],
            CODE_REPO: ['Dépôt code', 'dark'],
            PRESENTATION: ['Présentation', 'info'],
            DEMO_VIDEO: ['Vidéo démo', 'warning'],
            OTHER: ['Autre', 'secondary']
        };
        const entry = labels[status] || [status || '—', 'secondary'];
        const textClass = entry[1] === 'warning' || entry[1] === 'info' ? ' text-dark' : '';
        return '<span class="badge bg-' + entry[1] + textClass + '">' + escapeHtml(entry[0]) + '</span>';
    }

    function formatError(err) {
        if (!err) {
            return 'Une erreur est survenue.';
        }
        if (err.fieldErrors && Object.keys(err.fieldErrors).length > 0) {
            const details = Object.values(err.fieldErrors).join(' ');
            return details || err.message;
        }
        return err.message || 'Une erreur est survenue.';
    }

    async function request(url, options) {
        const opts = Object.assign({ method: 'GET', headers: {} }, options || {});
        const method = opts.method.toUpperCase();
        const headers = new Headers(opts.headers);
        headers.set('Accept', 'application/json');

        if (opts.body !== undefined && !(opts.body instanceof FormData)) {
            headers.set('Content-Type', 'application/json');
            opts.body = typeof opts.body === 'string' ? opts.body : JSON.stringify(opts.body);
        }

        if (['POST', 'PUT', 'PATCH', 'DELETE'].includes(method)) {
            const csrfToken = getMeta('_csrf');
            const csrfHeader = getMeta('_csrf_header');
            if (csrfToken && csrfHeader) {
                headers.set(csrfHeader, csrfToken);
            }
        }

        const response = await fetch(url, Object.assign({}, opts, {
            method: method,
            headers: headers,
            credentials: 'same-origin'
        }));

        if (response.status === 204) {
            return null;
        }

        const contentType = response.headers.get('content-type') || '';
        const isJson = contentType.includes('application/json');
        const payload = isJson ? await response.json() : null;

        if (!response.ok) {
            const error = new Error(
                (payload && payload.message) ? payload.message : 'Erreur HTTP ' + response.status
            );
            error.status = response.status;
            error.fieldErrors = (payload && payload.fieldErrors) ? payload.fieldErrors : {};
            error.payload = payload;
            throw error;
        }

        return payload;
    }

    window.ApiClient = {
        request: request,
        get: (url) => request(url, { method: 'GET' }),
        post: (url, body) => request(url, { method: 'POST', body: body }),
        put: (url, body) => request(url, { method: 'PUT', body: body }),
        patch: (url, body) => request(url, { method: 'PATCH', body: body }),
        del: (url) => request(url, { method: 'DELETE' }),
        escapeHtml: escapeHtml,
        isSafeHttpUrl: isSafeHttpUrl,
        formatDate: formatDate,
        formatDateTime: formatDateTime,
        toDatetimeLocalValue: toDatetimeLocalValue,
        showToast: showToast,
        buildBadge: buildBadge,
        formatError: formatError
    };
})(window);

