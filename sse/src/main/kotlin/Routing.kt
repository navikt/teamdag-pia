package no.nav.pia.teamdag

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.sse.SSE
import io.ktor.server.sse.heartbeat
import io.ktor.server.sse.sse
import io.ktor.sse.ServerSentEvent
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.milliseconds

val publiserteIder = mutableListOf<String>()

fun Application.configureRouting() {
    install(SSE)
    routing {
        // Dette blir kalt av kvittering-konsument
        get("/publiser/{id}") {
            val id = call.parameters["id"]!!
            publiserteIder.add(id)
        }

        // Dette vil være klient "polling"
        sse("publiserings-status/{id}") {
            val id = call.parameters["id"]!!

            while (!publiserteIder.contains(id)) { // repo.getStatus == PUBLISERER
                delay(1000)
                send(ServerSentEvent("IKKE_PUBLISERT"))
            }
            send(ServerSentEvent("PUBLISERT"))
        }
    }
}
