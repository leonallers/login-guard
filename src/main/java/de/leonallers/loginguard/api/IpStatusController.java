package de.leonallers.loginguard.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ip-status")
public class IpStatusController {

    //todo: ip needs its own validator
    @GetMapping("/{ip}")
    public IpStatusResponse getIpStatus(@PathVariable @NotBlank @Size(min = 7, max = 15) String ip) {
        return new IpStatusResponse("1.1.1.1", true);
    }

}
