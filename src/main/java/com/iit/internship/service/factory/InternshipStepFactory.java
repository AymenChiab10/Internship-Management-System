package com.iit.internship.service.factory;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;

import java.util.List;

/** Creates the standard progression steps attached to a new internship. */
public interface InternshipStepFactory {

    List<InternshipStep> createDefaultSteps(Internship internship);
}
