package com.mashiverse.app.di.modules

import com.mashiverse.data.remote.KtorClient
import com.mashiverse.data.remote.apis.IpfsApi
import com.mashiverse.data.remote.apis.MashitApi
import io.ktor.client.HttpClient
import org.koin.dsl.module

val networkModule = module {

    single<HttpClient> { KtorClient.client() }
    factory<IpfsApi> { IpfsApi(get()) }
    factory<MashitApi> { MashitApi(get()) }
}