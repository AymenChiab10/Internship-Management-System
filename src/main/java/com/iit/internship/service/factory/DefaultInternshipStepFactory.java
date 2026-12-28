package com.iit.internship.service.factory;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DefaultInternshipStepFactory implements InternshipStepFactory {

    private static final List<StepTemplate> DEFAULT_STEPS = List.of(
            new StepTemplate("Cahier des charges", "Analyse des besoins et rédaction du cahier des charges."),
            new StepTemplate("Conception", "Modélisation UML, architecture logicielle et conception de la base de données."),
            new StepTemplate("Développement", "Implémentation itérative des fonctionnalités demandées."),
            new StepTemplate("Tests et validation", "Tests unitaires, tests d'intégration et validation technique."),
            new StepTemplate("Rapport final", "Rédaction du rapport final et préparation de la soutenance.")
    );

    @Override
    public List<InternshipStep> createDefaultSteps(Internship internship) {
        long totalDays = Math.max(DEFAULT_STEPS.size(),
                ChronoUnit.DAYS.between(internship.getStartDate(), internship.getEndDate()));

        return DEFAULT_STEPS.stream()
                .map(template -> {
                    int order = DEFAULT_STEPS.indexOf(template) + 1;
                    long offsetDays = (totalDays * order) / DEFAULT_STEPS.size();
                    LocalDate dueDate = internship.getStartDate().plusDays(offsetDays);
                    if (dueDate.isAfter(internship.getEndDate())) {
                        dueDate = internship.getEndDate();
                    }
                    return new InternshipStep(internship, template.title(), template.description(), order, dueDate);
                })
                .toList();
    }

    private record StepTemplate(String title, String description) {
    }
}
