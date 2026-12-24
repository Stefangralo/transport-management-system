package com.transportmanagement.point.application.port.driving;

import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.shared.domain.Code;
import java.util.Collection;
import java.util.Map;

/** What other modules need to refer to points. */
public interface FindPointsUseCase {

    /** By id. The ones that do not exist are missing. */
    Map<Long, OperationalPoint> findByIds(Collection<Long> ids);

    Map<Code, Long> idsByCode();
}
