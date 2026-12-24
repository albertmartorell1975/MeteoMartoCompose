package com.martorell.albert.meteomartocompose.data.auth

import com.martorell.albert.meteomartocompose.data.auth.sources.AuthLocalDataSource
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.framework.db.MeteoMartoDatabase
import com.martorell.albert.meteomartocompose.utils.toRoom
import dagger.Lazy
import javax.inject.Inject

/** Local auth data source that injects `MeteoMartoDatabase` lazily to keep Room off the cold-start path. */
class AuthRoomDataSource @Inject constructor(
    private val db: Lazy<MeteoMartoDatabase>,
) : AuthLocalDataSource {

    override suspend fun newUser(user: UserDomain) {
        db.get().userDao().insertUser(user.toRoom())
    }
}
