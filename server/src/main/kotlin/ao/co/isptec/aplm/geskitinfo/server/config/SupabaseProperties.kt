package ao.co.isptec.aplm.geskitinfo.server.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "geskitinfo.supabase")
data class SupabaseProperties(
    val url: String = "",
    val publishableKey: String = "",
    val serviceRoleKey: String = "",
    val jwksUrl: String = "",
)
