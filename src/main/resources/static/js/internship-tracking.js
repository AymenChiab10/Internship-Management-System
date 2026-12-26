/**
 * Module CSR pour le suivi dynamique d'un stage (etapes, avancements, livrables, reunions, observations).
 * Fonctionne sans rechargement complet de la page via les endpoints REST JSON.
 */
(function (window) {
    'use strict';

    const api = window.ApiClient;
    if (!api) {
        return;
    }

    let state = {
        internshipId: null,
        role: null,
        steps: [],
        meetings: [],
        progress: [],
        deliverables: [],
        observations: []
    };

    function canManageAsTeacher() {
        return state.role === 'ROLE_TEACHER';
    }

    function canManageAsStudent() {
        return state.role === 'ROLE_STUDENT';
    }

    function canAddStep() {
        return state.role === 'ROLE_TEACHER' || state.role === 'ROLE_ADMIN';
    }

    function setInlineError(elementId, message) {
        const el = document.getElementById(elementId);
        if (!el) {
            return;
        }
        if (!message) {
            el.classList.add('d-none');
            el.textContent = '';
        } else {
            el.textContent = message;
            el.classList.remove('d-none');
        }
    }

    function populateStepSelects() {
        const options = ['<option value="">— Aucune étape spécifique —</option>']
            .concat(state.steps.map((s) =>
                '<option value="' + s.id + '">Étape ' + s.orderIndex + ' : ' + api.escapeHtml(s.title) + '</option>'
            )).join('');
        document.querySelectorAll('select[data-step-select="true"]').forEach((select) => {
            const current = select.value;
            select.innerHTML = options;
            if (current) {
                select.value = current;
            }
        });
    }

    function populateMeetingSelects() {
        const options = ['<option value="">— Aucune réunion associée —</option>']
            .concat(state.meetings.map((m) =>
                '<option value="' + m.id + '">' + api.escapeHtml(m.title) + ' (' + api.formatDateTime(m.scheduledAt) + ')</option>'
            )).join('');
        document.querySelectorAll('select[data-meeting-select="true"]').forEach((select) => {
            const current = select.value;
            select.innerHTML = options;
            if (current) {
                select.value = current;
            }
        });
    }

    async function loadDetail() {
        const detail = await api.get('/api/internships/' + state.internshipId);
        const pct = detail.latestProgressPercentage || 0;

        const validatedEl = document.getElementById('summary-validated-steps');
        if (validatedEl) {
            validatedEl.textContent = detail.validatedSteps + ' / ' + detail.totalSteps;
        }
        const progressEl = document.getElementById('summary-progress-value');
        if (progressEl) {
            progressEl.textContent = pct + '%';
        }
        const progressBar = document.getElementById('summary-progress-bar');
        if (progressBar) {
            progressBar.style.width = pct + '%';
            progressBar.setAttribute('aria-valuenow', String(pct));
        }
        const statusEl = document.getElementById('summary-status-badge');
        if (statusEl) {
            statusEl.innerHTML = api.buildBadge(detail.status);
        }
    }

    function renderSteps() {
        const container = document.getElementById('steps-list');
        if (!container) {
            return;
        }
        if (state.steps.length === 0) {
            container.innerHTML = '<div class="alert alert-light border mb-0">Aucune étape définie pour ce stage.</div>';
            populateStepSelects();
            return;
        }

        container.innerHTML = state.steps.map((step) => {
            let actions = '';
            if (canManageAsStudent() && step.status !== 'VALIDATED') {
                actions += '<button type="button" class="btn btn-sm btn-outline-primary" data-action="submit-step" data-id="' + step.id + '">Soumettre</button>';
            }
            if (canManageAsTeacher()) {
                actions +=
                    '<button type="button" class="btn btn-sm btn-success me-1" data-action="validate-step" data-status="VALIDATED" data-id="' + step.id + '">Valider</button>' +
                    '<button type="button" class="btn btn-sm btn-warning" data-action="validate-step" data-status="NEEDS_REVISION" data-id="' + step.id + '">Révision</button>';
            }
            if (canAddStep()) {
                actions += ' <button type="button" class="btn btn-sm btn-outline-danger ms-1" data-action="delete-step" data-id="' + step.id + '" title="Supprimer">Suppr.</button>';
            }

            const validationMeta = step.validatedByTeacherName
                ? '<div class="small text-muted mt-1">Évalué par <strong>' + api.escapeHtml(step.validatedByTeacherName) + '</strong>' +
                  (step.validatedAt ? ' le ' + api.formatDateTime(step.validatedAt) : '') +
                  (step.validationComment ? ' — « ' + api.escapeHtml(step.validationComment) + ' »' : '') + '</div>'
                : (step.validationComment
                    ? '<div class="small text-muted mt-1">Commentaire : « ' + api.escapeHtml(step.validationComment) + ' »</div>'
                    : '');

            return (
                '<div class="list-group-item py-3">' +
                '  <div class="d-flex flex-wrap justify-content-between align-items-start gap-2">' +
                '    <div>' +
                '      <div class="d-flex align-items-center gap-2 mb-1">' +
                '        <span class="badge text-bg-light border">#' + step.orderIndex + '</span>' +
                '        <strong class="mb-0">' + api.escapeHtml(step.title) + '</strong>' +
                '        ' + api.buildBadge(step.status) +
                '      </div>' +
                '      <div class="small text-muted">' + api.escapeHtml(step.description || '') + '</div>' +
                '      <div class="small text-secondary mt-1">Échéance : ' + api.formatDate(step.dueDate) + '</div>' +
                '      ' + validationMeta +
                '    </div>' +
                '    <div class="d-flex flex-wrap align-items-center">' + actions + '</div>' +
                '  </div>' +
                '</div>'
            );
        }).join('');

        populateStepSelects();
    }

    function renderProgress() {
        const container = document.getElementById('progress-list');
        if (!container) {
            return;
        }
        if (state.progress.length === 0) {
            container.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">Aucun avancement déclaré.</td></tr>';
            return;
        }

        container.innerHTML = state.progress.map((p) => {
            const deleteBtn = canManageAsStudent()
                ? '<button type="button" class="btn btn-sm btn-outline-danger" data-action="delete-progress" data-id="' + p.id + '">Suppr.</button>'
                : '—';
            return (
                '<tr>' +
                '  <td><strong>' + api.escapeHtml(p.title) + '</strong><div class="small text-muted">' + api.escapeHtml(p.description) + '</div></td>' +
                '  <td>' + (p.stepTitle ? api.escapeHtml(p.stepTitle) : '<span class="text-muted">Général</span>') + '</td>' +
                '  <td style="min-width: 140px;">' +
                '    <div class="d-flex align-items-center gap-2">' +
                '      <div class="progress flex-grow-1" style="height: 8px;"><div class="progress-bar" style="width:' + p.completionPercentage + '%"></div></div>' +
                '      <span class="small fw-semibold">' + p.completionPercentage + '%</span>' +
                '    </div>' +
                '  </td>' +
                '  <td class="small text-muted">' + api.formatDateTime(p.declaredAt) + '</td>' +
                '  <td class="text-end">' + deleteBtn + '</td>' +
                '</tr>'
            );
        }).join('');
    }

    function renderDeliverables() {
        const container = document.getElementById('deliverables-list');
        if (!container) {
            return;
        }
        if (state.deliverables.length === 0) {
            container.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">Aucun livrable déposé.</td></tr>';
            return;
        }

        container.innerHTML = state.deliverables.map((d) => {
            const linkHtml = api.isSafeHttpUrl(d.resourceUrl)
                ? '<a href="' + api.escapeHtml(d.resourceUrl) + '" target="_blank" rel="noopener noreferrer" class="btn btn-sm btn-outline-primary">Ouvrir</a>'
                : '<span class="text-muted small">URL invalide</span>';
            const deleteBtn = canManageAsStudent()
                ? ' <button type="button" class="btn btn-sm btn-outline-danger" data-action="delete-deliverable" data-id="' + d.id + '">Suppr.</button>'
                : '';
            return (
                '<tr>' +
                '  <td><strong>' + api.escapeHtml(d.title) + '</strong><div class="small text-muted">' + api.escapeHtml(d.description || '') + '</div></td>' +
                '  <td>' + api.buildBadge(d.type) + '</td>' +
                '  <td>' + (d.stepTitle ? api.escapeHtml(d.stepTitle) : '<span class="text-muted">Général</span>') + '</td>' +
                '  <td class="small text-muted">' + api.formatDateTime(d.submittedAt) + '</td>' +
                '  <td class="text-end text-nowrap">' + linkHtml + deleteBtn + '</td>' +
                '</tr>'
            );
        }).join('');
    }

    function renderMeetings() {
        const container = document.getElementById('meetings-list');
        if (!container) {
            return;
        }
        if (state.meetings.length === 0) {
            container.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">Aucune réunion planifiée.</td></tr>';
            populateMeetingSelects();
            return;
        }

        container.innerHTML = state.meetings.map((m) => {
            let actions = '—';
            if (canManageAsTeacher()) {
                actions = '';
                if (m.status === 'SCHEDULED') {
                    actions += '<button type="button" class="btn btn-sm btn-outline-success me-1" data-action="meeting-status" data-status="COMPLETED" data-id="' + m.id + '">Terminer</button>';
                    actions += '<button type="button" class="btn btn-sm btn-outline-secondary me-1" data-action="meeting-status" data-status="CANCELLED" data-id="' + m.id + '">Annuler</button>';
                }
                actions += '<button type="button" class="btn btn-sm btn-outline-danger" data-action="delete-meeting" data-id="' + m.id + '">Suppr.</button>';
            }

            const location = m.locationOrLink
                ? (api.isSafeHttpUrl(m.locationOrLink)
                    ? '<a href="' + api.escapeHtml(m.locationOrLink) + '" target="_blank" rel="noopener noreferrer">Lien visio</a>'
                    : api.escapeHtml(m.locationOrLink))
                : '—';

            return (
                '<tr>' +
                '  <td><strong>' + api.escapeHtml(m.title) + '</strong>' +
                (m.agenda ? '<div class="small text-muted">' + api.escapeHtml(m.agenda) + '</div>' : '') +
                (m.summary ? '<div class="small text-success mt-1">CR : ' + api.escapeHtml(m.summary) + '</div>' : '') + '</td>' +
                '  <td class="small">' + api.formatDateTime(m.scheduledAt) + '<div class="text-muted">' + m.durationMinutes + ' min</div></td>' +
                '  <td>' + api.buildBadge(m.mode) + '<div class="small mt-1">' + location + '</div></td>' +
                '  <td>' + api.buildBadge(m.status) + '</td>' +
                '  <td class="text-end text-nowrap">' + actions + '</td>' +
                '</tr>'
            );
        }).join('');

        populateMeetingSelects();
    }

    function renderObservations() {
        const container = document.getElementById('observations-list');
        if (!container) {
            return;
        }
        if (state.observations.length === 0) {
            container.innerHTML = '<div class="alert alert-light border mb-0">Aucune observation enregistrée.</div>';
            return;
        }

        container.innerHTML = state.observations.map((o) => {
            const deleteBtn = canManageAsTeacher()
                ? '<button type="button" class="btn btn-sm btn-outline-danger" data-action="delete-observation" data-id="' + o.id + '">Suppr.</button>'
                : '';
            const contextTags = [
                o.stepTitle ? '<span class="badge text-bg-light border">Étape : ' + api.escapeHtml(o.stepTitle) + '</span>' : '',
                o.meetingTitle ? '<span class="badge text-bg-light border">Réunion : ' + api.escapeHtml(o.meetingTitle) + '</span>' : ''
            ].filter(Boolean).join(' ');

            return (
                '<div class="list-group-item py-3">' +
                '  <div class="d-flex justify-content-between align-items-start gap-2">' +
                '    <div>' +
                '      <div class="d-flex flex-wrap align-items-center gap-2 mb-1">' +
                '        ' + api.buildBadge(o.type) +
                '        <span class="small fw-semibold">' + api.escapeHtml(o.authorTeacherName) + '</span>' +
                '        <span class="small text-muted">' + api.formatDateTime(o.createdAt) + '</span>' +
                '        ' + contextTags +
                '      </div>' +
                '      <p class="mb-0">' + api.escapeHtml(o.content) + '</p>' +
                '    </div>' +
                '    <div>' + deleteBtn + '</div>' +
                '  </div>' +
                '</div>'
            );
        }).join('');
    }

    async function refreshAll() {
        const results = await Promise.all([
            api.get('/api/internships/' + state.internshipId + '/steps'),
            api.get('/api/internships/' + state.internshipId + '/progress'),
            api.get('/api/internships/' + state.internshipId + '/deliverables'),
            api.get('/api/internships/' + state.internshipId + '/meetings'),
            api.get('/api/internships/' + state.internshipId + '/observations')
        ]);
        state.steps = results[0] || [];
        state.progress = results[1] || [];
        state.deliverables = results[2] || [];
        state.meetings = results[3] || [];
        state.observations = results[4] || [];

        renderSteps();
        renderProgress();
        renderDeliverables();
        renderMeetings();
        renderObservations();
        await loadDetail();
    }

    function bindForms() {
        const stepForm = document.getElementById('form-add-step');
        if (stepForm) {
            stepForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                setInlineError('error-step-form', null);
                try {
                    await api.post('/api/internships/' + state.internshipId + '/steps', {
                        title: stepForm.title.value.trim(),
                        description: stepForm.description.value.trim() || null,
                        orderIndex: parseInt(stepForm.orderIndex.value, 10),
                        dueDate: stepForm.dueDate.value || null
                    });
                    stepForm.reset();
                    api.showToast('Étape ajoutée.', 'success');
                    state.steps = await api.get('/api/internships/' + state.internshipId + '/steps');
                    renderSteps();
                    await loadDetail();
                } catch (err) {
                    setInlineError('error-step-form', api.formatError(err));
                }
            });
        }

        const progressForm = document.getElementById('form-add-progress');
        if (progressForm) {
            progressForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                setInlineError('error-progress-form', null);
                try {
                    const stepIdVal = progressForm.stepId.value;
                    await api.post('/api/internships/' + state.internshipId + '/progress', {
                        title: progressForm.title.value.trim(),
                        description: progressForm.description.value.trim(),
                        completionPercentage: parseInt(progressForm.completionPercentage.value, 10),
                        stepId: stepIdVal ? parseInt(stepIdVal, 10) : null
                    });
                    progressForm.reset();
                    api.showToast('Avancement déclaré.', 'success');
                    await Promise.all([
                        api.get('/api/internships/' + state.internshipId + '/progress').then((d) => { state.progress = d || []; renderProgress(); }),
                        api.get('/api/internships/' + state.internshipId + '/steps').then((d) => { state.steps = d || []; renderSteps(); }),
                        loadDetail()
                    ]);
                } catch (err) {
                    setInlineError('error-progress-form', api.formatError(err));
                }
            });
        }

        const deliverableForm = document.getElementById('form-add-deliverable');
        if (deliverableForm) {
            deliverableForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                setInlineError('error-deliverable-form', null);
                try {
                    const stepIdVal = deliverableForm.stepId.value;
                    await api.post('/api/internships/' + state.internshipId + '/deliverables', {
                        title: deliverableForm.title.value.trim(),
                        description: deliverableForm.description.value.trim() || null,
                        type: deliverableForm.type.value,
                        resourceUrl: deliverableForm.resourceUrl.value.trim(),
                        stepId: stepIdVal ? parseInt(stepIdVal, 10) : null
                    });
                    deliverableForm.reset();
                    api.showToast('Livrable déposé.', 'success');
                    state.deliverables = await api.get('/api/internships/' + state.internshipId + '/deliverables');
                    renderDeliverables();
                } catch (err) {
                    setInlineError('error-deliverable-form', api.formatError(err));
                }
            });
        }

        const meetingForm = document.getElementById('form-add-meeting');
        if (meetingForm) {
            meetingForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                setInlineError('error-meeting-form', null);
                try {
                    await api.post('/api/internships/' + state.internshipId + '/meetings', {
                        title: meetingForm.title.value.trim(),
                        scheduledAt: meetingForm.scheduledAt.value,
                        durationMinutes: parseInt(meetingForm.durationMinutes.value, 10),
                        mode: meetingForm.mode.value,
                        locationOrLink: meetingForm.locationOrLink.value.trim() || null,
                        agenda: meetingForm.agenda.value.trim() || null,
                        summary: null,
                        status: 'SCHEDULED'
                    });
                    meetingForm.reset();
                    api.showToast('Réunion planifiée.', 'success');
                    state.meetings = await api.get('/api/internships/' + state.internshipId + '/meetings');
                    renderMeetings();
                } catch (err) {
                    setInlineError('error-meeting-form', api.formatError(err));
                }
            });
        }

        const observationForm = document.getElementById('form-add-observation');
        if (observationForm) {
            observationForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                setInlineError('error-observation-form', null);
                try {
                    const stepIdVal = observationForm.stepId.value;
                    const meetingIdVal = observationForm.meetingId.value;
                    await api.post('/api/internships/' + state.internshipId + '/observations', {
                        type: observationForm.type.value,
                        content: observationForm.content.value.trim(),
                        stepId: stepIdVal ? parseInt(stepIdVal, 10) : null,
                        meetingId: meetingIdVal ? parseInt(meetingIdVal, 10) : null
                    });
                    observationForm.reset();
                    api.showToast('Observation ajoutée.', 'success');
                    state.observations = await api.get('/api/internships/' + state.internshipId + '/observations');
                    renderObservations();
                } catch (err) {
                    setInlineError('error-observation-form', api.formatError(err));
                }
            });
        }
    }

    function bindDelegatedActions() {
        const root = document.getElementById('tracking-root');
        root.addEventListener('click', async (e) => {
            const btn = e.target.closest('[data-action]');
            if (!btn) {
                return;
            }
            const action = btn.getAttribute('data-action');
            const id = parseInt(btn.getAttribute('data-id'), 10);

            try {
                if (action === 'submit-step') {
                    await api.patch('/api/steps/' + id + '/submit');
                    api.showToast('Étape soumise pour validation.', 'success');
                    state.steps = await api.get('/api/internships/' + state.internshipId + '/steps');
                    renderSteps();
                } else if (action === 'validate-step') {
                    const targetStatus = btn.getAttribute('data-status');
                    const comment = window.prompt(
                        targetStatus === 'VALIDATED'
                            ? 'Commentaire de validation (optionnel) :'
                            : 'Motif de la demande de révision (optionnel) :',
                        ''
                    );
                    if (comment === null) {
                        return;
                    }
                    await api.patch('/api/steps/' + id + '/validate', {
                        status: targetStatus,
                        validationComment: comment.trim() || null
                    });
                    api.showToast(targetStatus === 'VALIDATED' ? 'Étape validée.' : 'Révision demandée.', 'success');
                    state.steps = await api.get('/api/internships/' + state.internshipId + '/steps');
                    renderSteps();
                    await loadDetail();
                } else if (action === 'delete-step') {
                    if (!window.confirm('Supprimer cette étape ?')) {
                        return;
                    }
                    await api.del('/api/steps/' + id);
                    api.showToast('Étape supprimée.', 'info');
                    state.steps = await api.get('/api/internships/' + state.internshipId + '/steps');
                    renderSteps();
                    await loadDetail();
                } else if (action === 'delete-progress') {
                    if (!window.confirm('Supprimer cet avancement ?')) {
                        return;
                    }
                    await api.del('/api/progress/' + id);
                    api.showToast('Avancement supprimé.', 'info');
                    state.progress = await api.get('/api/internships/' + state.internshipId + '/progress');
                    renderProgress();
                    await loadDetail();
                } else if (action === 'delete-deliverable') {
                    if (!window.confirm('Supprimer ce livrable ?')) {
                        return;
                    }
                    await api.del('/api/deliverables/' + id);
                    api.showToast('Livrable supprimé.', 'info');
                    state.deliverables = await api.get('/api/internships/' + state.internshipId + '/deliverables');
                    renderDeliverables();
                } else if (action === 'meeting-status') {
                    const targetStatus = btn.getAttribute('data-status');
                    const existing = state.meetings.find((m) => m.id === id);
                    if (!existing) {
                        return;
                    }
                    let summary = existing.summary;
                    if (targetStatus === 'COMPLETED') {
                        const input = window.prompt('Compte rendu de la réunion (optionnel) :', existing.summary || '');
                        if (input === null) {
                            return;
                        }
                        summary = input.trim() || null;
                    }
                    await api.put('/api/meetings/' + id, {
                        title: existing.title,
                        scheduledAt: api.toDatetimeLocalValue(existing.scheduledAt),
                        durationMinutes: existing.durationMinutes,
                        mode: existing.mode,
                        locationOrLink: existing.locationOrLink,
                        agenda: existing.agenda,
                        summary: summary,
                        status: targetStatus
                    });
                    api.showToast('Réunion mise à jour.', 'success');
                    state.meetings = await api.get('/api/internships/' + state.internshipId + '/meetings');
                    renderMeetings();
                } else if (action === 'delete-meeting') {
                    if (!window.confirm('Supprimer cette réunion ?')) {
                        return;
                    }
                    await api.del('/api/meetings/' + id);
                    api.showToast('Réunion supprimée.', 'info');
                    state.meetings = await api.get('/api/internships/' + state.internshipId + '/meetings');
                    renderMeetings();
                } else if (action === 'delete-observation') {
                    if (!window.confirm('Supprimer cette observation ?')) {
                        return;
                    }
                    await api.del('/api/observations/' + id);
                    api.showToast('Observation supprimée.', 'info');
                    state.observations = await api.get('/api/internships/' + state.internshipId + '/observations');
                    renderObservations();
                }
            } catch (err) {
                api.showToast(api.formatError(err), 'danger');
            }
        });
    }

    document.addEventListener('DOMContentLoaded', async () => {
        const root = document.getElementById('tracking-root');
        if (!root) {
            return;
        }
        state.internshipId = parseInt(root.getAttribute('data-internship-id'), 10);
        state.role = root.getAttribute('data-role') || '';
        if (!state.internshipId) {
            return;
        }

        bindForms();
        bindDelegatedActions();

        try {
            await refreshAll();
        } catch (err) {
            api.showToast(api.formatError(err), 'danger');
        }
    });
})(window);

