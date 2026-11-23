package de.leonallers.loginguard.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ip-status")
public class IpStatusController {

    @GetMapping("/{ip}")
    public IpStatusResponse getIpStatus(@PathVariable String ip) {
        return new IpStatusResponse("1.1.1.1", true);
    }

}
