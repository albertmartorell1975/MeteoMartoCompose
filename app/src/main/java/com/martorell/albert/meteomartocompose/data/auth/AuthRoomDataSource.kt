package com.martorell.albert.meteomartocompose.data.auth

import com.martorell.albert.meteomartocompose.data.auth.sources.AuthLocalDataSource
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.framework.db.MeteoMartoDatabase
import com.martorell.albert.meteomartocompose.utils.toRoom

/** Local auth data source that resolves MeteoMartoDatabase via a lazy provider to keep Room off the cold-start path. */
class AuthRoomDataSource(
    private val databaseProvider: () -> MeteoMartoDatabase,
) : AuthLocalDataSource {

    override suspend fun newUser(user: UserDomain) {
        databaseProvider().userDao().insertUser(user.toRoom())
    }
}
