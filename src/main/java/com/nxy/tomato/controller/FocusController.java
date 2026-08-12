package com.nxy.tomato.controller;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.service.FocusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/focus")
@RequiredArgsConstructor
public class FocusController {

    private final FocusService focusService;

    @PostMapping("/block")
    public Result<String> block(@RequestBody Map<String, List<String>> body) {
        List<String> domains = body.get("domains");
        return focusService.blockSites(domains);
    }

    @PostMapping("/unblock")
    public Result<String> unblock() {
        return focusService.unblockSites();
    }
}
