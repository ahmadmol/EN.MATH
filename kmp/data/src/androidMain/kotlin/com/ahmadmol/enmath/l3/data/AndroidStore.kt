package com.ahmadmol.enmath.l3.data

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.ahmadmol.enmath.l3.core.Store
import com.ahmadmol.enmath.l3.data.db.L3Db

/** the device database (enmath-l3.db in the app's private storage) */
fun androidStore(context: Context): Store = SqlStore(AndroidSqliteDriver(L3Db.Schema, context.applicationContext, "enmath-l3.db"))
