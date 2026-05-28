package com.zestio.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zestio.core.data.local.entity.UserEntity
import com.zestio.core.data.local.dao.UserDao

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ZestioDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "zestio_db"
    }
}
