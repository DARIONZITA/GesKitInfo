package ao.co.isptec.aplm.geskitinfo.server.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class HealthController {

    @GetMapping("/health")
    fun health(): Map<String, String> = mapOf(
        "status" to "UP",
        "servico" to "GesKitInfo",
    )
}
