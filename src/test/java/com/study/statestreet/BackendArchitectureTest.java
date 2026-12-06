package com.study.statestreet;

import com.study.statestreet.booking.domain.Reservation;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackendArchitectureTest {
    private static final String BASE_PACKAGE = "com.study.statestreet.";
    private static final Pattern CORE_CLASS = Pattern.compile("^com\\.study\\.statestreet\\.[^.]+\\.(application|domain)\\.");
    private static final Pattern DEPENDENCY = Pattern.compile("^\\s+(\\S+)\\s+->\\s+(\\S+)\\s+(.+)$");

    @Test
    void coreIsIndependentOfFrameworksAndInboundAdaptersUseInputPorts() throws Exception {
        Path classes = Path.of(Reservation.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var output = new StringWriter();
        var writer = new PrintWriter(output);
        int result = ToolProvider.findFirst("jdeps").orElseThrow().run(writer, writer,
                "--ignore-missing-deps", "-verbose:class", "-filter:none", classes.toString());
        assertEquals(0, result, output::toString);

        var violations = new ArrayList<String>();
        int checked = 0;
        for (String line : output.toString().lines().toList()) {
            var dependency = DEPENDENCY.matcher(line);
            if (!dependency.matches()) continue;
            String source = dependency.group(1);
            String target = dependency.group(2);
            var core = CORE_CLASS.matcher(source);
            if (core.find()) {
                checked++;
                if (!allowedInCore(core.group(1), target, dependency.group(3).strip())) {
                    violations.add(line.strip());
                }
            } else if (source.contains(".adapter.in.") && target.startsWith(BASE_PACKAGE)
                    && (target.contains(".application.port.out.") || target.contains(".adapter.out."))) {
                violations.add(line.strip());
            }
        }
        assertTrue(checked > 0, "jdeps must analyze the compiled core");
        assertTrue(violations.isEmpty(), () -> String.join(System.lineSeparator(), violations));
    }

    private static boolean allowedInCore(String sourceLayer, String target, String module) {
        if (module.equals("java.base")) return true;
        var core = CORE_CLASS.matcher(target);
        return core.find() && (sourceLayer.equals("application") || core.group(1).equals("domain"));
    }
}
