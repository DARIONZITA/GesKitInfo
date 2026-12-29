package ao.co.isptec.aplm.geskitinfo.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class GesKitInfoServerApplication

fun main(args: Array<String>) {
    runApplication<GesKitInfoServerApplication>(*args)
}
