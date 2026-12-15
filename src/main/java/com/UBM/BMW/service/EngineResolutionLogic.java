package com.UBM.BMW.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.UBM.BMW.domain.ChassisRef;
import com.UBM.BMW.domain.EngineApplication;
import com.UBM.BMW.domain.Vehicle;
import com.UBM.BMW.util.Drivetrain;
import com.UBM.BMW.util.ModelNames;

import static java.lang.String.join;

public final class EngineResolutionLogic
{
    private EngineResolutionLogic()
    {

    }
    public static EngineResolution resolve(Vehicle vehicle, List<ChassisRef> chassis, List<EngineApplication> application)
    {
        Integer year = vehicle.modelYear();
        ModelNames.Parsed parsed = ModelNames.parse(join(vehicle.model(),vehicle.trim()));
        String model = parsed == null ? null : parsed.base();
        String carVariant = parsed == null || parsed.variants().isEmpty() ? null : parsed.variants().get(0);
        String carDrive
    }

}
