package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.AbsenceRepository;
import com.transportmanagement.fleet.application.port.driven.DriverRepository;
import com.transportmanagement.fleet.application.port.driving.AbsenceCommand;
import com.transportmanagement.fleet.application.port.driving.ManageAbsencesUseCase;
import com.transportmanagement.fleet.domain.DriverAbsence;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every change takes the driver first, so two requests cannot add overlapping absences at the same time. */
@Service
@Transactional
@RequiredArgsConstructor
class AbsenceService implements ManageAbsencesUseCase {

    private final AbsenceRepository absences;
    private final DriverRepository drivers;

    @Override
    @Transactional(readOnly = true)
    public List<DriverAbsence> list(long driverId) {
        drivers.findById(driverId).orElseThrow(() -> new NotFoundException("Driver", driverId));
        return absences.findByDriver(driverId);
    }

    @Override
    public DriverAbsence create(long driverId, AbsenceCommand command) {
        List<DriverAbsence> existing = takeDriver(driverId);
        DriverAbsence absence = command.toAbsence(null, null, driverId);
        requireFreeDays(absence, existing);
        return absences.save(absence);
    }

    @Override
    public DriverAbsence update(long driverId, long id, AbsenceCommand command) {
        List<DriverAbsence> existing = takeDriver(driverId);
        DriverAbsence current = find(id, existing);
        Versions.requireCurrent(command.version(), current.version());
        DriverAbsence updated = command.toAbsence(id, current.version(), driverId);
        requireFreeDays(updated, existing.stream().filter(other -> other.id() != id).toList());
        return updated.equals(current) ? current : absences.save(updated);
    }

    @Override
    public void delete(long driverId, long id) {
        find(id, takeDriver(driverId));
        absences.delete(id);
    }

    private List<DriverAbsence> takeDriver(long driverId) {
        drivers.findByIdToChange(driverId).orElseThrow(() -> new NotFoundException("Driver", driverId));
        return absences.findByDriver(driverId);
    }

    private static DriverAbsence find(long id, List<DriverAbsence> absences) {
        return absences.stream()
                .filter(absence -> absence.id() == id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Absence", id));
    }

    private static void requireFreeDays(DriverAbsence absence, List<DriverAbsence> others) {
        others.stream().filter(absence::overlaps).findFirst().ifPresent(other -> {
            throw new ConflictException("OVERLAPPING_ABSENCE",
                    "The driver is already absent from " + other.from() + " to " + other.to());
        });
    }
}
