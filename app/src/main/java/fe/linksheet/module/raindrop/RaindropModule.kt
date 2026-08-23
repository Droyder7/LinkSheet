package fe.linksheet.module.raindrop

import org.koin.dsl.module

val RaindropModule = module {
    single { RaindropApi(httpClient = get()) }
}
