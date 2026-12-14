package com.mashiverse.app.di.modules

import com.mashiverse.app.db.daos.HistoryDao
import com.mashiverse.app.db.daos.ImageDao
import com.mashiverse.app.db.daos.UserDao
import org.koin.dsl.module

val daoModule = module {

    factory<UserDao> { UserDao() }
    factory<ImageDao> { ImageDao() }
    single<HistoryDao> { HistoryDao() }
}