/**
 * Module CSR pour le tableau de bord administrateur : chargement dynamique des statistiques JSON.
 */
(function (window) {
    'use strict';

    const api = window.ApiClient;
    if (!api) {
        return;
    }

    const STATUS_LABELS = {
        PLANNED: { label: 'Planifiés', color: 'bg-secondary' },
        IN_PROGRESS: { label: 'En cours', color: 'bg-primary' },
        COMPLETED: { label: 'Terminés', color: 'bg-success' },
        CANCELLED: { label: 'Annulés', color: 'bg-dark' }
    };

    const TYPE_LABELS = {
        INITIATION: { label: 'Initiation', color: 'bg-info' },
        PERFECTIONNEMENT: { label: 'Perfectionnement', color: 'bg-warning' },
        PFE: { label: 'PFE', color: 'bg-primary' }
    };

    function setStatText(key, value) {
        document.querySelectorAll('[data-stat="' + key + '"]').forEach((el) => {
            el.textContent = value;
        });
    }

    function renderBreakdown(containerId, mapData, total, meta) {
        const container = document.getElementById(containerId);
        if (!container) {
            return;
        }
        const entries = Object.entries(mapData || {});
        if (entries.length === 0) {
            container.innerHTML = '<p class="text-muted small mb-0">Aucune donnée disponible.</p>';
            return;
        }

        container.innerHTML = entries.map(([key, count]) => {
            const info = meta[key] || { label: key, color: 'bg-secondary' };
            const pct = total > 0 ? Math.round((count * 100) / total) : 0;
            return (
                '<div class="mb-3">' +
                '  <div class="d-flex justify-content-between small mb-1">' +
                '    <span class="fw-medium">' + api.escapeHtml(info.label) + '</span>' +
                '    <span class="text-muted">' + count + ' (' + pct + '%)</span>' +
                '  </div>' +
                '  <div class="progress" style="height: 8px;">' +
                '    <div class="progress-bar ' + info.color + '" role="progressbar" style="width: ' + pct + '%" aria-valuenow="' + pct + '" aria-valuemin="0" aria-valuemax="100"></div>' +
                '  </div>' +
                '</div>'
            );
        }).join('');
    }

    async function loadStats(showSuccessToast) {
        const refreshBtn = document.getElementById('btn-refresh-stats');
        const errorBox = document.getElementById('stats-error-alert');
        if (errorBox) {
            errorBox.classList.add('d-none');
        }
        if (refreshBtn) {
            refreshBtn.disabled = true;
        }

        try {
            const stats = await api.get('/api/stats/dashboard');
            setStatText('totalStudents', stats.totalStudents);
            setStatText('totalTeachers', stats.totalTeachers);
            setStatText('totalCompanies', stats.totalCompanies);
            setStatText('totalInternships', stats.totalInternships);
            setStatText('internshipsWithoutTeacher', stats.internshipsWithoutTeacher);
            setStatText('totalMeetingsScheduled', stats.totalMeetingsScheduled);
            setStatText('validatedSteps', stats.validatedSteps + ' / ' + stats.totalSteps);
            setStatText('stepValidationRate', stats.stepValidationRate + '%');

            const rateBar = document.getElementById('step-validation-rate-bar');
            if (rateBar) {
                rateBar.style.width = stats.stepValidationRate + '%';
                rateBar.setAttribute('aria-valuenow', String(stats.stepValidationRate));
            }

            renderBreakdown('stats-by-status', stats.internshipsByStatus, stats.totalInternships, STATUS_LABELS);
            renderBreakdown('stats-by-type', stats.internshipsByType, stats.totalInternships, TYPE_LABELS);

            const updatedAtEl = document.getElementById('stats-last-updated');
            if (updatedAtEl) {
                updatedAtEl.textContent = 'Actualisé à ' + new Date().toLocaleTimeString('fr-FR');
            }

            if (showSuccessToast) {
                api.showToast('Statistiques actualisées.', 'success');
            }
        } catch (err) {
            if (errorBox) {
                errorBox.textContent = api.formatError(err);
                errorBox.classList.remove('d-none');
            } else {
                api.showToast(api.formatError(err), 'danger');
            }
        } finally {
            if (refreshBtn) {
                refreshBtn.disabled = false;
            }
        }
    }

    document.addEventListener('DOMContentLoaded', () => {
        const root = document.getElementById('admin-stats-root');
        if (!root) {
            return;
        }
        const refreshBtn = document.getElementById('btn-refresh-stats');
        if (refreshBtn) {
            refreshBtn.addEventListener('click', () => loadStats(true));
        }
        loadStats(false);
    });
})(window);

