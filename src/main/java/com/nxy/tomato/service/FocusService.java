package com.nxy.tomato.service;

import com.nxy.tomato.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
public class FocusService {

    @Value("${focus.script.path:scripts}")
    private String scriptPath;

    @Value("${focus.enabled:true}")
    private boolean enabled;

    public Result<String> blockSites(List<String> domains) {
        if (!enabled) {
            return Result.success("Focus block disabled");
        }
        if (domains == null || domains.isEmpty()) {
            return Result.error("No domains to block");
        }
        return executeScript("block-sites.ps1", domains);
    }

    public Result<String> unblockSites() {
        if (!enabled) {
            return Result.success("Focus block disabled");
        }
        return executeScript("unblock-sites.ps1", null);
    }

    private Result<String> executeScript(String scriptName, List<String> domains) {
        try {
            String scriptDir = System.getProperty("user.dir") + "/" + scriptPath;
            ProcessBuilder pb;
            if (domains != null && !domains.isEmpty()) {
                pb = new ProcessBuilder(
                        "powershell.exe",
                        "-ExecutionPolicy", "Bypass",
                        "-File", scriptDir + "/" + scriptName,
                        "-Domains", String.join(",", domains)
                );
            } else {
                pb = new ProcessBuilder(
                        "powershell.exe",
                        "-ExecutionPolicy", "Bypass",
                        "-File", scriptDir + "/" + scriptName
                );
            }
            pb.redirectErrorStream(true);
            Process process = pb.start();

            int exitCode = process.waitFor();
            String output = new String(process.getInputStream().readAllBytes());

            if (exitCode == 0) {
                log.info("Script {} executed: {}", scriptName, output.trim());
                return Result.success(output.trim());
            } else {
                log.error("Script {} failed: {}", scriptName, output);
                return Result.error("Failed: " + output.trim());
            }
        } catch (IOException | InterruptedException e) {
            log.error("Script execution error: {}", e.getMessage());
            Thread.currentThread().interrupt();
            return Result.error("Error: " + e.getMessage());
        }
    }
}
