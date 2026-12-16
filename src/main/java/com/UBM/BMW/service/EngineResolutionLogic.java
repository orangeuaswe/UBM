package com.UBM.BMW.service;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import com.UBM.BMW.domain.ChassisRef;
import com.UBM.BMW.domain.EngineApplication;
import com.UBM.BMW.domain.Vehicle;
import com.UBM.BMW.util.Drivetrain;
import com.UBM.BMW.util.ModelNames;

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
        String carDrive = parsed == null ? null : Drivetrain.drive(parsed.drive());
        String carTransmission = Drivetrain.transmission(vehicle.tranny());
        String hint = vehicle.engineHint() == null ? null : vehicle.engineHint().trim().toUpperCase(Locale.ROOT);
        if(hint != null && hint.isEmpty())
        {
            hint = null;
        }
        String chassisCode = vehicle.chassisCode();
        StringBuilder note = new StringBuilder();
        if(chassisCode == null && model != null)
        {
            Set<String> matches = new LinkedHashSet<>();
            for(EngineApplication engineApplication : application)
            {
                if(model.equals(ModelNames.normalize(engineApplication.modelName())) && engineApplication.matchYear(year) && chassisContainsYear(chassis, engineApplication.chassisCode(), year))
                {
                    matches.add(engineApplication.chassisCode());
                }

            }
            if(matches.size() == 1)
            {
                chassisCode = matches.iterator().next();
            }
            else if(matches.size() > 1)
            {
                note.append("Chassis is ambiguous for this model/year (").append(String.join(",",matches)).append(").");
            }
        }
        final String chassisFinal = chassisCode;
        List<EngineApplication> options = application.stream().filter(a -> chassisFinal != null && chassisFinal.equals(a.chassisCode())).filter(a -> model != null && model.equals(ModelNames.normalize(a.modelName()))).filter(a -> a.matchYear(year)).toList();
        List<EngineApplication> rows = options;
        if(carVariant != null)
        {
            rows = narrow(rows, a-> carVariant.equals(a.variant()), "variant '" + carVariant+"'", note);
        }
        if(carDrive != null)
        {
            rows = narrow(rows, a-> a.drive() == null || carDrive.equals(a.drive()) || carDrive.equals("rwd") && "fwd".equals(a.drive()), "drive '" + carDrive + "'", note);
        }
        if(carTransmission != null)
        {
            rows = narrow(rows, a -> a.transmission() == null || carTransmission.equals(a.transmission()), "transmission '" + carTransmission + "'", note);
        }
        String transmission = firstNonNull(agreed(rows, EngineApplication::transmission), carTransmission);
        String drive = firstNonNull(agreed(rows, EngineApplication::drive), carDrive);
        String variant = carVariant != null ? carVariant : agreed(rows, a -> a.variant() == null ? "base" : a.variant());
        Integer power = agreed(rows, EngineApplication::powerHP);
        if(rows.size() > 1 && (variant == null || transmission == null || drive == null || power == null))
        {
            note.append("Spec does not exist; could be ").append(describe(rows)).append(". ");
        }
        Set<String> engines = new LinkedHashSet<>();
        rows.forEach(a -> engines.add(a.engineCode()));
        final String hintFinal = hint;
        Optional<String> hintMatch = engines.stream().filter(e->hintFinal != null && hintFinal.startsWith(e.toUpperCase(Locale.ROOT))).findFirst();
        if(hintMatch.isPresent()) {
            return new EngineResolution(
                    chassisCode,
                    hintMatch.get(),
                    "DECODED",
                    "decoder",
                    note.toString().trim(),
                    variant,
                    transmission,
                    drive,
                    power
            );
        }
            if(engines.size() == 1) {
                String conflict = hint != null ? "Decoder reported '" + hint + "', which does not match the reference table. " : "";
                return new EngineResolution(
                        chassisCode,
                        engines.iterator().next(),
                        "INFERRED",
                        "fallback",
                        (note + conflict + "Engine is inferred from chassis, model, and year").trim(),
                        variant,
                        transmission,
                        drive,
                        power
                );
            }
            if(engines.size() > 1)
            {
                return new EngineResolution(
                        chassisCode,
                        null,
                        "INFERRED",
                        "fallback",
                        (note + "Several engines possible: " + String.join(", ", engines)+ ". Verify from the vin or engine bay.").trim(),
                        variant,
                        transmission,
                        drive,
                        power
                        );
            }
            if(hint != null && hint.matches("^[A-Z]\\d{2}.*"))
            {
                return new EngineResolution(
                        chassisCode,
                        hint.substring(0,3),
                        "DECODED",
                        "decoder",
                        (note + "Engine taken from decoder, no reference for this chassis/model.").trim(),
                        carVariant,
                        carTransmission,
                        carDrive,
                        null
                );
            }
            return new EngineResolution(
                    chassisCode,
                    null,
                    "INFERRED",
                    "fallback",
                    (note + "No engine can be determined.").trim(),
                    carVariant,
                    carTransmission,
                    carDrive,
                    null
            );
    }
    private static List<EngineApplication> narrow(List<EngineApplication> rows, Predicate<EngineApplication> keep, String what, StringBuilder note)
    {
        if(rows.isEmpty())
        {
            return rows;
        }
        List<EngineApplication> kept = rows.stream().filter(keep).toList();
        if(kept.isEmpty())
        {
            note.append("No reference row matches ").append(what).append(", ignored it. ");
            return rows;
        }
        return kept;
    }
    private static <T> T agreed(List <EngineApplication> rows, Function<EngineApplication, T> field)
    {
        Set<T> values = rows.stream().map(field).collect(Collectors.toCollection((LinkedHashSet::new)));
        if(values.size() != 1)
        {
            return null;
        }
        return values.iterator().next();
    }
    private static String describe(List<EngineApplication> rows)
    {
    return rows.stream().map(a -> (a.variant() == null ? "base": a.variant()) + " (" + Objects.toString(a.transmission(), "?") + "," + Objects.toString(a.drive(), "?")+ ","
            + (a.powerHP() == null ? "?" : a.powerHP() + "hp") + ")"
    ).distinct().collect(Collectors.joining(" / "));
    }
    private static String firstNonNull(String first, String second)
    {
        return first != null ? first : second;
    }
    private static String join(String model, String trim)
    {
        if(trim == null || trim.isBlank())
        {
            return model;
        }
        return model == null ? trim:model + " " + trim;
    }
    private static boolean chassisContainsYear(List<ChassisRef> chassis, String code, Integer year)
    {
        if (year == null)
        {
            return true;
        }
        return chassis.stream().anyMatch(c-> c.code().equals(code) && c.containYear(year));
    }
}